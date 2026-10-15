import { useTranslation } from 'react-i18next';
import LanguageSelect from '@/components/LanguageSelect';
import { useState } from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import { Button } from '@/components/ui/button';
import SearchSidebar from '@/components/layout/SearchSidebar';
import ThemeSwitch from '@/components/ThemeSwitch';
import useMainMap from '@/hooks/useMainMap';
import useTheme from '@/hooks/useTheme';
import useAddressSearch from '@/hooks/useAddressSearch';
import { addressCoordinates } from '@/utils/addressCoordinates';

function MainMap() {
	const { t } = useTranslation();
	const { mapTarget, focusAddress } = useMainMap();
	const { theme, setTheme } = useTheme();
	const [sidebarOpen, setSidebarOpen] = useState(true);
	const [selected, setSelected] = useState(null);
	const addressSearch = useAddressSearch(addresses => {
		const first = addresses.find(address => addressCoordinates(address));
		setSelected(first ?? null);
		focusAddress(first);
	});

	function handleSearch(event) {
		event.preventDefault();
		addressSearch.search();
	}

	function selectAddress(address) {
		setSelected(address);
		focusAddress(address);
	}

	return (
		<main className="theme-surface flex h-dvh w-full overflow-hidden bg-background text-foreground">
			{sidebarOpen && <SearchSidebar {...addressSearch} selected={selected} onSelect={selectAddress} onSearch={handleSearch} />}
			<section className="relative flex min-w-0 flex-1 flex-col gap-3 p-3 pl-8 sm:p-4 sm:pl-8" aria-label={t('map.region')}>
				<Button
					variant="outline"
					size="icon-sm"
					className="absolute top-1/2 left-0 z-20 h-12 w-6 -translate-y-1/2 rounded-l-none rounded-r-lg border-l-0 bg-background shadow-sm"
					onClick={() => setSidebarOpen(open => !open)}
					aria-label={t(sidebarOpen ? 'map.closeSidebar' : 'map.openSidebar')}
					aria-expanded={sidebarOpen}
					aria-controls="search-sidebar"
				>
					{sidebarOpen ? <ChevronLeft /> : <ChevronRight />}
				</Button>
				<header className="flex min-h-10 shrink-0 flex-wrap items-center justify-end gap-3">
					<LanguageSelect />
					<ThemeSwitch theme={theme} setTheme={setTheme} />
				</header>
				<div className="relative min-h-0 flex-1 overflow-hidden rounded-2xl border bg-muted">
					<div ref={mapTarget} className="absolute inset-0" aria-label={t('map.background')} />
				</div>
			</section>
		</main>
	);
}

export default MainMap;
