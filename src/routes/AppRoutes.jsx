import { Navigate, Route, Routes } from 'react-router-dom';
import MainMap from '@/pages/mainMap';

export default function AppRoutes() {
	return (
		<Routes>
			<Route path="/" element={<MainMap />} />
			<Route path="*" element={<Navigate to="/" replace />} />
		</Routes>
	);
}
