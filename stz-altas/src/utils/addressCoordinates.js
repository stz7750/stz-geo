export function addressCoordinates(address) {
	if (address?.lon == null || address?.lat == null || String(address.lon).trim() === '' || String(address.lat).trim() === '') return null;
	const lon = Number(address.lon);
	const lat = Number(address.lat);
	return Number.isFinite(lon) && Number.isFinite(lat) && Math.abs(lon) <= 180 && Math.abs(lat) <= 90 ? [lon, lat] : null;
}
