package it.tic.stz.geo.batch.domain;

public record RoadAsset(String dataCode, String dataName, String dateType) {
    
    public record RoadAssetParam(String dataCode, String dataType, String fromDate, String toDate) {}
}
