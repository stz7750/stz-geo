import { Navigate, Route, Routes } from 'react-router-dom';
import MainMap from '@/pages/mainMap';
import BatchHistoryPage from '@/pages/batch/BatchHistoryPage';
import Spinner from '@/components/common/Spinner.jsx';

export default function AppRoutes() {
	return (
		<>
			<Spinner />
			<Routes>
				<Route path="/" element={<MainMap />} />
				<Route path="/batch-history" element={<BatchHistoryPage />} />
				<Route path="*" element={<Navigate to="/" replace />} />
			</Routes>
		</>
	);
}
