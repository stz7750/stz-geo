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

const DEFAULT_API_TIME_OUT = 3000;
export const customKy = ky.create({
	headers: { Accept: 'application/json' },
	timeout: DEFAULT_API_TIME_OUT,
	retry: {
		limit: 0,
	},
});
