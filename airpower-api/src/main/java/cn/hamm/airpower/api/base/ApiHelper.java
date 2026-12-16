package cn.hamm.airpower.api.base;

import cn.hamm.airpower.api.RequestUtil;
import cn.hamm.airpower.api.access.AbstractAccessInterceptor;
import cn.hamm.airpower.api.access.Access;
import cn.hamm.airpower.api.access.AccessConfig;
import cn.hamm.airpower.api.annotation.DisableRequestLog;
import cn.hamm.airpower.api.annotation.DisableResponseLog;
import cn.hamm.airpower.api.curd.CurdController;
import cn.hamm.airpower.api.permission.PermissionUtil;
import cn.hamm.airpower.api.query.page.QueryPageResponse;
import cn.hamm.airpower.core.Json;
import cn.hamm.airpower.core.StringUtil;
import cn.hamm.airpower.core.TraceUtil;
import cn.hamm.airpower.core.access.AccessTokenUtil;
import cn.hamm.airpower.core.common.RootModel;
import cn.hamm.airpower.core.desensitize.DesensitizeIgnore;
import cn.hamm.airpower.core.export.ExportUtil;
import cn.hamm.airpower.core.export.ExposeAll;
import cn.hamm.airpower.core.http.HttpConstant;
import cn.hamm.airpower.core.reflect.ReflectUtil;
import cn.hamm.airpower.exception.Errors;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * <h2>API 辅助类</h2>
 *
 * @author Hamm.cn
 */
@Service
@Slf4j
public class ApiHelper {
    @Autowired
    private HttpServletRequest request;

    @Autowired
    private HttpServletResponse response;

    @Autowired
    private ApiConfig apiConfig;

    @Autowired
    private AccessConfig accessConfig;

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * <h2>方法调用前</h2>
     *
     * @param method 请求的方法
     */
    public void beforeApiMethodCall(@NotNull Method method) {
        TraceUtil.setTraceId(getTraceId(request));
        Class<?> clazz = method.getDeclaringClass();
        Access access = PermissionUtil.getWhatNeedAccess(clazz, method);
        if (!access.isLogin()) {
            // 无需登录即视为有权限，不校验 RBAC
            return;
        }
        String authorizeHeader = accessConfig.getAuthorizeHeader();
        String accessToken = request.getHeader(authorizeHeader);

        // GET 参数传入的令牌优先，便于浏览器下载类场景
        String accessTokenFromParam = request.getParameter(authorizeHeader);
        if (StringUtils.hasText(accessTokenFromParam)) {
            accessToken = accessTokenFromParam;
        }
        Errors.UNAUTHORIZED.whenEmpty(accessToken);
        Class<? extends AbstractAccessInterceptor> accessInterceptorClass = accessConfig.getAccessInterceptorClass();
        Errors.FORBIDDEN.whenNull(accessInterceptorClass, "未配置权限拦截器");
        AbstractAccessInterceptor accessInterceptor = applicationContext.getBean(accessInterceptorClass);
        Errors.FORBIDDEN.whenNull(accessInterceptor, "获取权限拦截器实例失败");
        AccessTokenUtil.VerifiedToken verifiedToken = accessInterceptor.verifiedToken(accessToken);
        if (access.isAuthorize()) {
            accessInterceptor.checkUserPermission(verifiedToken, PermissionUtil.getPermissionIdentity(clazz, method));
        }
    }

    /**
     * <h2>获取 TraceId</h2>
     *
     * @param request 请求
     * @return TraceId
     */
    private String getTraceId(@NotNull HttpServletRequest request) {
        Boolean traceInHeader = apiConfig.getTraceInHeader();
        if (Objects.nonNull(traceInHeader) && traceInHeader) {
            String traceId = request.getHeader(HttpConstant.Header.TRACE_ID);
            if (StringUtil.hasText(traceId)) {
                return traceId;
            }
        }
        return UUID.randomUUID().toString();
    }

    /**
     * <h2>方法调用后</h2>
     *
     * @param method 请求的方法
     * @param body   响应的包体
     * @return 响应的包体
     */
    public Object afterMethodCall(Method method, Object body, Object controller) {
        if (apiConfig.getTraceInHeader()) {
            // header 传递 Trace_ID
            response.addHeader(HttpConstant.Header.TRACE_ID, TraceUtil.getTraceId());
        }
        if (body instanceof String string) {
            printLog(method, string);
            return string;
        }
        if (Objects.nonNull(controller)) {
            body = getResponseBody(body, (ApiController) controller, method);
            printLog(method, Json.toString(body));
            return body;
        }
        if (body instanceof RootModel model) {
            model.desensitize();
            model.excludeNotMeta();
            printLog(method, Json.toString(model));
            return model;
        }
        printLog(method, Json.toString(body));
        return body;
    }

    /**
     * 打印请求响应日志
     *
     * @param method   请求的方法
     * @param response 响应的包体
     */
    private void printLog(Method method, String response) {
        Map<String, Object> mapLogs = new HashMap<>();
        Map<String, Object> headers = getHeaderMap();
        mapLogs.put("headers", headers);
        mapLogs.put("request", getRequestString(method));
        mapLogs.put("response", getResponseString(method, response));
        log.info("请求响应: {} {} {} {}",
                request.getMethod(),
                request.getRequestURI(),
                RequestUtil.getIpAddress(request),
                Json.toString(mapLogs)
        );
    }

    /**
     * 获取响应包体
     *
     * @param method         请求的方法
     * @param responseResult 响应的包体
     * @return 响应的包体，全局关闭或方法标记禁用时返回空串
     */
    private String getResponseString(Method method, String responseResult) {
        String response = "";
        if (!apiConfig.getResponseLog()) {
            return response;
        }
        if (method != null) {
            DisableResponseLog disableResponseLog = ReflectUtil.getAnnotation(DisableResponseLog.class, method);
            if (Objects.nonNull(disableResponseLog) && disableResponseLog.value()) {
                // 禁用日志
                return response;
            }
        }
        return responseResult;
    }

    /**
     * 获取请求包体
     *
     * @param method 请求的方法
     * @return 请求包体，全局关闭、方法标记禁用或请求未被包装时返回空串
     */
    private String getRequestString(Method method) {
        String request = "";
        if (!apiConfig.getRequestLog()) {
            return request;
        }
        if (method != null) {
            DisableRequestLog disableRequestLog = ReflectUtil.getAnnotation(DisableRequestLog.class, method);
            if (Objects.nonNull(disableRequestLog) && disableRequestLog.value()) {
                // 禁用日志
                return request;
            }
        }
        return getRequestBody();
    }

    /**
     * 获取请求体
     *
     * @return 请求体
     * @apiNote 只能读到 {@code ContentCachingRequestWrapper} 缓存下来的内容，
     * 请求必须经过 {@code RequestFilter} 包装，否则恒返回空串
     */
    protected String getRequestBody() {
        String requestBody = "";
        // 判断是否是包装过的请求
        if (request instanceof ContentCachingRequestWrapper wrappedRequest) {
            byte[] bodyBytes = wrappedRequest.getContentAsByteArray();
            requestBody = new String(bodyBytes, StandardCharsets.UTF_8);
        }
        return requestBody;
    }

    /**
     * 获取请求头
     *
     * @return 请求头，只含配置里白名单列出的头
     */
    private @NotNull Map<String, Object> getHeaderMap() {
        Map<String, Object> mapHeaders = new HashMap<>();
        String[] requestLogHeaders = apiConfig.getRequestLogHeaders();
        for (String key : requestLogHeaders) {
            mapHeaders.put(key, request.getHeader(key));
        }
        return mapHeaders;
    }

    /**
     * 获取响应结果
     *
     * @param result     响应结果
     * @param controller 控制器实例
     * @param method     请求的方法
     * @return 处理后的数据
     * @apiNote 只有 {@link Json} 会被处理，控制器直接返回裸对象时原样放行
     * @apiNote 未标记 {@link ExposeAll} 时自动把控制器的实体类加入白名单，
     * 即 CURD 接口默认返回实体的全部 {@code @Meta} 字段
     */
    @Contract("null, _, _ -> null")
    private <M extends RootModel> Object getResponseBody(Object result, ApiController controller, Method method) {
        if (!(result instanceof Json json)) {
            // 返回不是JsonData 原样返回
            return result;
        }
        String traceId = TraceUtil.getTraceId();
        if (!apiConfig.getTraceInHeader()) {
            json.setTraceId(traceId);
        }
        Object data = json.getData();
        if (Objects.isNull(data)) {
            return json;
        }

        // 获取暴露所有字段的类列表
        @NotNull List<Class<? extends RootModel>> whiteList;
        ExposeAll exposeAll = ReflectUtil.getAnnotation(ExposeAll.class, method);
        if (Objects.nonNull(exposeAll)) {
            whiteList = Arrays.stream(exposeAll.value()).toList();
        } else {
            whiteList = new ArrayList<>();
            try {
                Class<M> entityClass = null;
                // 如果没有标记 自动读取实体类
                if (controller instanceof CurdController<?, ?, ?> curdController) {
                    //noinspection unchecked
                    entityClass = (Class<M>) curdController.getEntityClass();
                }
                if (Objects.nonNull(entityClass)) {
                    whiteList.add(entityClass);
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }

        // 是否需要忽略脱敏
        DesensitizeIgnore desensitizeIgnore = ReflectUtil.getAnnotation(DesensitizeIgnore.class, method);
        boolean isDesensitize = Objects.isNull(desensitizeIgnore);

        Object object = filterModelValue(data, whiteList, isDesensitize);
        json.setData(object);
        // 其他数据 原样返回
        return json;
    }

    /**
     * 模型数据过滤
     *
     * @param data          数据
     * @param classList     暴露所有字段的类列表
     * @param isDesensitize 是否需要脱敏
     * @param <M>           数据类型
     * @return 处理后的数据
     * @apiNote 递归下钻分页对象与集合，原地修改元素后返回，调用方拿到的仍是同一批对象
     */
    private <M extends RootModel> @NotNull Object filterModelValue(
            @NotNull Object data,
            @NotNull List<Class<? extends RootModel>> classList,
            boolean isDesensitize
    ) {
        if (data instanceof QueryPageResponse) {
            // 如果 data 分页对象
            @SuppressWarnings("unchecked")
            QueryPageResponse<M> queryPageResponse = (QueryPageResponse<M>) data;
            queryPageResponse.getList().forEach(item -> filterModelValue(item, classList, isDesensitize));
            return queryPageResponse;
        }
        Class<?> dataCls = data.getClass();
        if (data instanceof Collection) {
            // 如果是集合
            Collection<?> collection = ExportUtil.getCollectWithoutNull(
                    (Collection<?>) data, dataCls
            );
            collection.stream()
                    .toList()
                    .forEach(item -> {
                        if (RootModel.isModel(item.getClass())) {
                            filterModelValue(item, classList, isDesensitize);
                        }
                    });
            return collection;
        }
        if (RootModel.isModel(dataCls)) {
            // 如果 data 是 Model
            @SuppressWarnings("unchecked")
            M model = ((M) data);
            model.excludeNotMetaAndDesensitize(classList, isDesensitize);
            return model;
        }
        return data;
    }
}
