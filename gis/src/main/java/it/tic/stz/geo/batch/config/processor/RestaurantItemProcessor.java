package it.tic.stz.geo.batch.config.processor;

import it.tic.stz.geo.common.util.RestaurantDataConverter;
import it.tic.stz.geo.common.util.StzMap;
import org.springframework.batch.infrastructure.item.ItemProcessor;

public class RestaurantItemProcessor implements ItemProcessor<StzMap, StzMap> {
    @Override
    public StzMap process(StzMap item) {
        return RestaurantDataConverter.convert(item);
    }
}
