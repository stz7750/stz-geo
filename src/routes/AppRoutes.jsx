import { Navigate, Route, Routes } from 'react-router-dom';
import MainMap from '@/pages/mainMap';
import BatchHistoryPage from '@/pages/batch/BatchHistoryPage';

export default function AppRoutes() {
	return (
		<Routes>
			<Route path="/" element={<MainMap />} />
			<Route path="/batch-history" element={<BatchHistoryPage />} />
			<Route path="*" element={<Navigate to="/" replace />} />
		</Routes>
	);
}
