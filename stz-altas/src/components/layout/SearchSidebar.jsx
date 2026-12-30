import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { LoaderCircle, Search, X } from 'lucide-react';
import AddressResults from '@/components/AddressResults';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';

export default function SearchSidebar({ query, setQuery, results, status, page, search, selected, onSelect, onSearch }) {
	const { t } = useTranslation();
	const [resultsOpen, setResultsOpen] = useState(false);

	function submit(event) {
		onSearch(event);
		if (query.trim()) setResultsOpen(true);
	}

	return (
		<div className="atlas-desktop-search pointer-events-none absolute inset-y-4 left-[15px] z-10 hidden w-[360px] max-w-[calc(100%-2rem)] flex-col gap-2 md:flex">
			<form
				onSubmit={submit}
				role="search"
				aria-label={t('search.title')}
				className="pointer-events-auto flex shrink-0 items-center gap-2 rounded-2xl border bg-card p-1.5 pl-4 text-card-foreground shadow-sm"
			>
				<Input
					type="search"
					value={query}
					onChange={event => setQuery(event.target.value)}
					aria-label={t('search.inputLabel')}
					placeholder={t('search.placeholder')}
					className="h-10 min-w-0 flex-1 border-0 bg-transparent px-0 shadow-none focus-visible:ring-0 dark:bg-transparent"
				/>
				<Button
					type="submit"
					size="icon-lg"
					className="rounded-xl"
					disabled={!query.trim() || status === 'loading'}
					aria-label={t('search.title')}
				>
					{status === 'loading' ? <LoaderCircle className="animate-spin motion-reduce:animate-none" /> : <Search />}
				</Button>
			</form>
			{resultsOpen && status !== 'idle' && (
				<section
					aria-label={t('search.results')}
					className="pointer-events-auto flex max-h-[65dvh] min-h-0 flex-col overflow-hidden rounded-2xl border bg-card text-card-foreground shadow-sm"
				>
					<header className="flex shrink-0 items-center justify-between border-b px-4 py-2">
						<h2 className="text-sm font-semibold">{t('search.results')}</h2>
						<Button
							type="button"
							variant="ghost"
							size="icon-sm"
							onClick={() => setResultsOpen(false)}
							aria-label={t('search.closeResults')}
						>
							<X />
						</Button>
					</header>
					<div className="min-h-0 overflow-y-auto overscroll-contain p-4">
						<AddressResults
							results={results}
							status={status}
							page={page}
							search={search}
							selected={selected}
							onSelect={onSelect}
						/>
					</div>
				</section>
			)}
		</div>
	);
}
