import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import ko from './ko.json';
import ja from './ja.json';
import en from './en.json';

const supportedLanguages = ['ko', 'ja', 'en'];
let language = 'ko';
try {
	const saved = localStorage.getItem('atlas-language');
	if (supportedLanguages.includes(saved)) language = saved;
} catch {
	/* Use Korean when storage is unavailable. */
}

function syncLanguage(language) {
	document.documentElement.lang = language;
	document.title = i18n.t('app.name');
	try {
		localStorage.setItem('atlas-language', language);
	} catch {
		/* Language switching still works without storage. */
	}
}

i18n.on('languageChanged', syncLanguage);
i18n.use(initReactI18next).init({
	resources: { ko: { translation: ko }, ja: { translation: ja }, en: { translation: en } },
	lng: language,
	fallbackLng: 'ko',
	supportedLngs: supportedLanguages,
	interpolation: { escapeValue: false },
});

export default i18n;
