import { ApiRequest } from '@/services/apiRequest.js';

export async function searchAddresses(search, { page = 1, size = 20, signal } = {}) {
	const response = await ApiRequest.get('geo/address', {
		params: { search: search.trim(), page, size },
		signal,
		throwHttpErrors: false,
	});
	if (!response.ok) throw new Error(`Address search failed: ${response.status}`);
	const body = await response.json();
	if (body.code !== 200 || (body.data !== null && !Array.isArray(body.data))) {
		throw new Error('Invalid address search response');
	}
	return body.data ?? [];
}
