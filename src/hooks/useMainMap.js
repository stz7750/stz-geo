import { useEffect, useRef } from 'react';
import createMainMap from '@/utils/createMainMap';

export default function useMainMap() {
	const mapTarget = useRef(null);

	useEffect(() => {
		const map = createMainMap(mapTarget.current);
		const resizeObserver = new ResizeObserver(() => map.updateSize());
		resizeObserver.observe(mapTarget.current);
		return () => {
			resizeObserver.disconnect();
			map.dispose();
		};
	}, []);
	return mapTarget;
}
