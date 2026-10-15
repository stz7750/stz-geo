import { useEffect, useRef } from 'react';
import Attribution from 'ol/control/Attribution.js';
import i18n from '@/i18n';
import createMainMap from '@/utils/createMainMap';

export default function useMainMap() {
	const mapTarget = useRef(null);

	useEffect(() => {
		const map = createMainMap(mapTarget.current);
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
			map.dispose();
		};
	}, []);
	return mapTarget;
}
