/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : apiRequest.js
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
import { customKy } from '@/services/customKy.js';
import { useSpinnerStore } from '@/store/common/useSpinnerStore.js';
import { StzUtils } from 'stzutil-js/browser';

export const HTTP_GET = 'GET';
export const HTTP_POST = 'POST';
export const HTTP_PATCH = 'PATCH';
export const HTTP_PUT = 'PUT';
export const HTTP_DELETE = 'DELETE';
export const BASE_URL = import.meta.env.VITE_BASE_API;

const validParams = query => {
	return Object.entries(query ?? {}).filter(([, value]) => value !== undefined);
};

const switchHttpMethod = (method, requestBody, query) => {
	switch (method) {
		case HTTP_GET: {
			const params = validParams(query);

			return {
				method,
				searchParams: new URLSearchParams(params),
			};
		}

		case HTTP_POST:
		case HTTP_PUT:
		case HTTP_PATCH:
			return {
				method,
				json: requestBody,
			};

		case HTTP_DELETE: {
			const params = validParams(query);

			return StzUtils.isEmpty(requestBody)
				? { method, searchParams: params }
				: { method, json: requestBody, searchParams: params };
		}
		default:
			throw new Error(`지원하지 않는 HTTP 메서드: ${method}`);
	}
};

async function request(method, url, requestBody, options = {}) {
	if (!BASE_URL) throw new Error('VITE_BASE_API가 설정되지 않았습니다.');
	const apiBase = new URL(BASE_URL, window.location.origin);
	if (import.meta.env.DEV) {
		apiBase.href = new URL(apiBase.pathname, window.location.origin).href;
	}
	apiBase.pathname = `${apiBase.pathname.replace(/\/+$/, '')}/`;

	const requestUrl = new URL(url.replace(/^\/+/, ''), apiBase);
	const { params, ...kyOptions } = options;
	const methodOptions = switchHttpMethod(method, requestBody, params);
	const { start, stop } = useSpinnerStore.getState();

	start();
	try {
		return await customKy(requestUrl, {
			...methodOptions,
			...kyOptions,
		});
	} finally {
		stop();
	}
}

export const ApiRequest = {
	request,
	get(url, options = {}) {
		return request(HTTP_GET, url, undefined, options);
	},
	post(url, requestBody, options = {}) {
		return request(HTTP_POST, url, requestBody, options);
	},
	patch(url, requestBody, options = {}) {
		return request(HTTP_PATCH, url, requestBody, options);
	},
	put(url, requestBody, options = {}) {
		return request(HTTP_PUT, url, requestBody, options);
	},
	delete(url, { body, ...options } = {}) {
		return request(HTTP_DELETE, url, body, options);
	},
};
