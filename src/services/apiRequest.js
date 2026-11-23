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
import { StzUtils } from 'stzutil-js/browser';

export const HTTP_GET = 'GET';
export const HTTP_POST = 'POST';
export const HTTP_PATCH = 'PATCH';
export const HTTP_PUT = 'PUT';
export const HTTP_DELETE = 'DELETE';
export const BASE_URL = 'https://stz-nas.myqnapcloud.com/gis/api/';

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
	const requestUrl = new URL(url.replace(/^\/+/, ''), BASE_URL);
	const { params, ...kyOptions } = options;
	const methodOptions = switchHttpMethod(method, requestBody, params);
	const response = await customKy(requestUrl, {
		...methodOptions,
		...kyOptions,
	});

	return response;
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
