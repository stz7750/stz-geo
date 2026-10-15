import i18n from '@/i18n';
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
		throw new Error(i18n.t('map.missingUrl'));
	}

	return new Map({
		target,
		controls: defaultControls({ zoom: false, rotate: false, attributionOptions: { tipLabel: i18n.t('map.attributions') } }),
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
