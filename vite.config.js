import { fileURLToPath, URL } from 'node:url';
import process from 'node:process';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';
import { defineConfig, loadEnv } from 'vite';

export default defineConfig(({ mode }) => {
	const env = loadEnv(mode, process.cwd(), 'VITE_');
	const api = env.VITE_BASE_API ? new URL(env.VITE_BASE_API) : null;

	return {
		base: '/gis/',
		plugins: [react(), tailwindcss()],
		resolve: {
			alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) },
		},
		server: {
			proxy: api ? { [api.pathname.replace(/\/$/, '')]: { target: api.origin, changeOrigin: true } } : {},
		},
	};
});
