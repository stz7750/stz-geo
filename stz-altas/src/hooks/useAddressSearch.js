import { useEffect, useRef, useState } from 'react';
import { searchAddresses } from '@/services/geo/addressApi';

export default function useAddressSearch(onResults) {
	const [query, setQuery] = useState('');
	const [results, setResults] = useState([]);
	const [status, setStatus] = useState('idle');
	const [page, setPage] = useState(1);
	const [searchedQuery, setSearchedQuery] = useState('');
	const controller = useRef(null);

	useEffect(() => () => controller.current?.abort(), []);

	async function search(nextPage) {
		const term = nextPage === undefined ? query.trim() : searchedQuery;
		nextPage ??= 1;
		if (!term) return;
		controller.current?.abort();
		const request = new AbortController();
		controller.current = request;
		setStatus('loading');
		setResults([]);
		onResults([]);
		try {
			const addresses = await searchAddresses(term, { page: nextPage, signal: request.signal });
			if (request.signal.aborted) return;
			setResults(addresses);
			setPage(nextPage);
			setSearchedQuery(term);
			setStatus('success');
			onResults(addresses);
		} catch {
			if (!request.signal.aborted) setStatus('error');
		}
	}

	return { query, setQuery, results, status, page, search };
}
