import Feature from 'ol/Feature.js';
import Point from 'ol/geom/Point.js';
import VectorLayer from 'ol/layer/Vector.js';
import VectorSource from 'ol/source/Vector.js';
import { fromLonLat } from 'ol/proj.js';
import { Circle, Fill, Stroke, Style } from 'ol/style.js';
import { addressCoordinates } from '@/utils/addressCoordinates';
import { useCallback, useEffect, useRef } from 'react';
import Attribution from 'ol/control/Attribution.js';
import i18n from '@/i18n';
import createMainMap from '@/utils/createMainMap';
import { useMapStore } from '@/store/map/useMapStore';

export default function useMainMap() {
	const mapTarget = useRef(null);
	const setMap = useMapStore(state => state.setMap);
	const markerRef = useRef(null);

	const focusAddress = useCallback(address => {
		const map = useMapStore.getState().map;
		const source = markerRef.current;
		source?.clear();
		const coordinates = addressCoordinates(address);
		if (!map || !coordinates) return;
		const center = fromLonLat(coordinates, map.getView().getProjection());
		source.addFeature(new Feature({ geometry: new Point(center) }));
		map.getView().cancelAnimations();
		map.getView().animate({ center, zoom: 18, duration: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 0 : 650 });
	}, []);

	useEffect(() => {
		const map = createMainMap(mapTarget.current);
		const marker = new VectorSource();
		map.addLayer(
			new VectorLayer({
				source: marker,
				style: new Style({
					image: new Circle({ radius: 9, fill: new Fill({ color: '#2563eb' }), stroke: new Stroke({ color: '#fff', width: 3 }) }),
				}),
			})
		);
		setMap(map);
		markerRef.current = marker;
		const updateAttribution = () => {
			map.getControls()
				.getArray()
				.filter(control => control instanceof Attribution)
				.forEach(control => map.removeControl(control));
			map.addControl(new Attribution({ tipLabel: i18n.t('map.attributions') }));
		};
		i18n.on('languageChanged', updateAttribution);
		const resizeObserver = new ResizeObserver(() => map.updateSize());
		resizeObserver.observe(mapTarget.current);
		return () => {
			i18n.off('languageChanged', updateAttribution);
			resizeObserver.disconnect();
			if (useMapStore.getState().map === map) setMap(null);
			markerRef.current = null;
			map.dispose();
		};
	}, [setMap]);
	return { mapTarget, focusAddress };
}
