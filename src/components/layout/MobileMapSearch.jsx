import { useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import SideBarMenu from '@/components/layout/SideBarMenu';
import { useTranslation } from 'react-i18next';
import { ArrowRight, List, LoaderCircle, Search, X } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import AddressResults from '@/components/AddressResults';
import LanguageSelect from '@/components/LanguageSelect';
import ThemeSwitch from '@/components/ThemeSwitch';

export default function MobileMapSearch({
	query,
	setQuery,
	results,
	status,
	page,
	search,
	selected,
	onSelect,
	onSearch,
	theme,
	setTheme,
}) {
	const { t } = useTranslation();
	const [resultsOpen, setResultsOpen] = useState(false);
	const inputRef = useRef(null);

	function submit(event) {
		onSearch(event);
		if (!query.trim()) return;
		setResultsOpen(true);
		inputRef.current?.blur();
	}

	function select(address) {
		onSelect(address);
		setResultsOpen(false);
	}

	return (
		<div className="pointer-events-none absolute inset-0 z-20 md:hidden">
			<div className="absolute inset-x-4 top-[max(16px,env(safe-area-inset-top))] flex flex-col gap-3">
				<div className="flex items-center gap-2">
					<div className="pointer-events-auto">
						<SideBarMenu theme={theme} setTheme={setTheme} />
					</div>
					<form
						onSubmit={submit}
						className="pointer-events-auto flex h-14 min-w-0 flex-1 items-center gap-2 rounded-full border bg-card py-1 pr-1 pl-4 text-card-foreground shadow-lg"
						role="search"
						aria-label={t('search.title')}
					>
						<Input
							ref={inputRef}
							type="search"
							value={query}
							onChange={event => setQuery(event.target.value)}
							aria-label={t('search.inputLabel')}
							placeholder={t('search.placeholder')}
							className="h-11 min-w-0 border-0 bg-transparent px-1 text-base shadow-none focus-visible:ring-0 dark:bg-transparent"
						/>
						<Button
							type="submit"
							size="icon-lg"
							className="size-11 shrink-0 rounded-full"
							aria-label={t('search.title')}
							disabled={!query.trim() || status === 'loading'}
						>
							{status === 'loading' ? (
								<LoaderCircle className="animate-spin motion-reduce:animate-none" />
							) : (
								<Search />
							)}
						</Button>
					</form>
				</div>
				<div className="flex flex-wrap items-start justify-end gap-2">
					<Button asChild variant="outline" className="pointer-events-auto">
						<Link to="/batch-history">배치 이력</Link>
					</Button>
					<div className="pointer-events-auto rounded-md shadow-md">
						<LanguageSelect />
					</div>
					<div className="pointer-events-auto rounded-xl shadow-md">
						<ThemeSwitch theme={theme} setTheme={setTheme} />
					</div>
				</div>
			</div>
			{resultsOpen && status !== 'idle' ? (
				<section
					className="mobile-results pointer-events-auto absolute inset-x-0 bottom-0 flex max-h-[44dvh] flex-col rounded-t-3xl border bg-card text-card-foreground shadow-2xl"
					aria-label={t('search.results')}
				>
					<div className="mx-auto mt-2 h-1 w-9 shrink-0 rounded-full bg-muted-foreground/30" aria-hidden="true" />
					<header className="flex shrink-0 items-center justify-between px-5 py-2">
						<h2 className="text-sm font-semibold">{t('search.results')}</h2>
						<Button
							variant="ghost"
							size="icon"
							className="size-11 rounded-full"
							onClick={() => setResultsOpen(false)}
							aria-label={t('search.closeResults')}
						>
							<X />
						</Button>
					</header>
					<div className="min-h-0 overflow-y-auto overscroll-contain px-5 pb-[max(20px,env(safe-area-inset-bottom))]">
						<AddressResults
							results={results}
							status={status}
							page={page}
							search={search}
							selected={selected}
							onSelect={select}
						/>
					</div>
				</section>
			) : (
				<div className="absolute inset-x-4 bottom-[max(28px,env(safe-area-inset-bottom))] flex justify-center">
					<Button
						variant="secondary"
						className="pointer-events-auto h-12 gap-2 rounded-full border bg-card px-5 text-card-foreground shadow-lg"
						onClick={() => (status === 'idle' ? inputRef.current?.focus() : setResultsOpen(true))}
					>
						{status === 'idle' ? <Search /> : <List />}
						{t(status === 'idle' ? 'search.title' : 'search.results')}
						<ArrowRight className="size-3.5" />
					</Button>
				</div>
			)}
		</div>
	);
}
