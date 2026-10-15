export async function searchAddresses(search, { page = 1, size = 20, signal } = {}) {
	const baseUrl = import.meta.env.VITE_BASE_API;
	if (!baseUrl) throw new Error('Missing VITE_BASE_API');
	const apiBase = import.meta.env.DEV ? new URL(baseUrl, window.location.origin).pathname : baseUrl;
	const url = new URL(`${apiBase.replace(/\/$/, '')}/geo/address`, window.location.origin);
	url.search = new URLSearchParams({ search: search.trim(), page, size }).toString();
	const response = await fetch(url, { signal, headers: { Accept: 'application/json' } });
	if (!response.ok) throw new Error(`Address search failed: ${response.status}`);
	const body = await response.json();
	if (body.code !== 200 || (body.data !== null && !Array.isArray(body.data))) {
		throw new Error('Invalid address search response');
	}
	return body.data ?? [];
}
