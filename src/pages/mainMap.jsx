import SideBarMenu from '@/components/layout/SideBarMenu';
import { useTranslation } from 'react-i18next';
import LanguageSelect from '@/components/LanguageSelect';
import { useState } from 'react';
import SearchSidebar from '@/components/layout/SearchSidebar';
import MobileMapSearch from '@/components/layout/MobileMapSearch';
import ThemeSwitch from '@/components/ThemeSwitch';
import useMainMap from '@/hooks/useMainMap';
import useTheme from '@/hooks/useTheme';
import useAddressSearch from '@/hooks/useAddressSearch';
import { addressCoordinates } from '@/utils/addressCoordinates';

function MainMap() {
	const { t } = useTranslation();
	const { mapTarget, focusAddress } = useMainMap();
	const { theme, setTheme } = useTheme();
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
		<main className="theme-surface relative flex h-dvh flex-col w-full overflow-hidden bg-background text-foreground">
			<header className="hidden h-16 shrink-0 items-center gap-3 border-b bg-card px-8 md:flex">
				<SideBarMenu theme={theme} setTheme={setTheme} />
				<span className="mr-auto text-lg font-semibold tracking-tight">{t('app.name')}</span>
				<LanguageSelect />
				<ThemeSwitch theme={theme} setTheme={setTheme} />
			</header>
			<section className="flex min-h-0 flex-1 md:p-4" aria-label={t('map.region')}>
				<div className="relative isolate min-w-0 flex-1 overflow-hidden bg-muted md:rounded-2xl md:border">
					<div ref={mapTarget} className="absolute inset-0" aria-label={t('map.background')} />
					<SearchSidebar {...addressSearch} selected={selected} onSelect={selectAddress} onSearch={handleSearch} />
				</div>
			</section>
			<MobileMapSearch
				{...addressSearch}
				selected={selected}
				onSelect={selectAddress}
				onSearch={handleSearch}
				theme={theme}
				setTheme={setTheme}
			/>
		</main>
	);
}

export default MainMap;
