import { useEffect, useRef } from 'react';
import createMainMap from './mainMap.js';

function App() {
	const mapTarget = useRef(null);

	useEffect(() => {
		const map = createMainMap(mapTarget.current);
		return () => map.dispose();
	}, []);

	return <main ref={mapTarget} className="h-dvh w-full" aria-label="배경지도" />;
}

export default App;
