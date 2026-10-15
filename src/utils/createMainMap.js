import Map from 'ol/Map.js';
import View from 'ol/View.js';
import TileLayer from 'ol/layer/Tile.js';
import XYZ from 'ol/source/XYZ.js';
import { fromLonLat } from 'ol/proj.js';
import { defaults as defaultControls } from 'ol/control/defaults.js';
import 'ol/ol.css';

export default function createMainMap(target) {
	const url = import.meta.env.VITE_BASE_MAP;
	if (!url) {
		throw new Error('VITE_BASE_MAP 환경변수를 설정해 주세요.');
	}

	return new Map({
		target,
		controls: defaultControls({ zoom: false, rotate: false }),
		layers: [
			new TileLayer({
				source: new XYZ({
					url,
					maxZoom: 19,
					attributions: '© VWorld',
				}),
			}),
		],
		view: new View({
			center: fromLonLat([127.035, 37.505]),
			zoom: 13,
			minZoom: 6,
			maxZoom: 19,
		}),
	});
}
