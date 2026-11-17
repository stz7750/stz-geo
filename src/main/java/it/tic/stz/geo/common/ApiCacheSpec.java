package it.tic.stz.geo.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ApiCacheSpec {
    GET_ADDR("getAddr", 600, 5_000);

    private final String cacheName;
    private final long ttlSeconds;
    private final long maxSize;
}
