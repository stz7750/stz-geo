/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : customKy.js
 * 📁 PACKAGE  : stz-geo-
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 11. 23.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 *   -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 *   - DATE : 2026/11/23 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
import ky from 'ky';
import { useSpinnerStore } from '@/store/common/useSpinnerStore.js';

const DEFAULT_API_TIME_OUT = 3000;
const { start, stop } = useSpinnerStore.getState();
export const customKy = ky.create({
	timeout: DEFAULT_API_TIME_OUT,
	retry: {
		limit: 0,
	},
	hooks: {
		beforeRequest: [
			(request, options) => {
				start();
			},
		],
		afterResponse: [
			async (request, options, response) => {
				stop();
			},
		],
		beforeError: [
			async error => {
				stop();
			},
		],
	},
});
