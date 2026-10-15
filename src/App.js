import { createElement } from 'react';
import { BrowserRouter } from 'react-router-dom';
import AppRoutes from '@/routes/AppRoutes';

export default function App() {
	return createElement(BrowserRouter, { basename: import.meta.env.BASE_URL }, createElement(AppRoutes));
}
