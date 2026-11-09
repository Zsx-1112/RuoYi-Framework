package com.ruoyi.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import com.ruoyi.common.core.constant.SecurityConstants;
import reactor.core.publisher.Mono;

/**
 * Strips {@link SecurityConstants#FROM_SOURCE} on every ingress request so whitelist paths cannot
 * bypass {@link AuthFilter} and spoof internal callers. Highest precedence runs before JWT filter.
 *
 * @author ruoyi
 */
@Component
public class StripFromSourceHeaderGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request =
                exchange.getRequest().mutate().headers(h -> h.remove(SecurityConstants.FROM_SOURCE)).build();
        return chain.filter(exchange.mutate().request(request).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
