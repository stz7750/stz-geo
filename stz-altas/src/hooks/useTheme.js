import { useEffect, useState } from 'react';

function initialTheme() {
	try {
		const saved = localStorage.getItem('atlas-theme');
		if (saved === 'dark' || saved === 'light') return saved;
	} catch {
		/* Storage can be unavailable in private browsing. */
	}
	return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
}

export default function useTheme() {
	const [theme, setTheme] = useState(initialTheme);

	useEffect(() => {
		document.documentElement.classList.toggle('dark', theme === 'dark');
		document.documentElement.style.colorScheme = theme;
		try {
			localStorage.setItem('atlas-theme', theme);
		} catch {
			/* Keep the toggle usable without storage. */
		}
	}, [theme]);
	return { theme, setTheme };
}
