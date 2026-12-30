/*
 * Copyright (c) 2024. &copy; STZ. All rights reserved
 */

import { createElement } from 'react';
import { FaHistory, FaMap } from 'react-icons/fa';
import MenuOpenIcon from '@/components/assets/images/menuOpen.svg';
import MenuCloseIcon from '@/components/assets/images/menuClose.svg';
import LogoutIcon from '@/components/assets/images/logout.svg';

const ICON_LABELS = { MAP: '지도', HISTORY: '배치 이력' };

const ICONS = {
	REACT: { MAP: FaMap, HISTORY: FaHistory },
	URL: { MENUOPEN: MenuOpenIcon, MENUCLOSE: MenuCloseIcon, LOGOUT: LogoutIcon },
};

export const makeIcon = ({ iconName, size = 24, type = 'REACT' }) => {
	const iconKey = iconName.toUpperCase();
	const IconSource = ICONS[type]?.[iconKey];
	if (!IconSource) return undefined;

	return type === 'REACT'
		? createElement(IconSource, { size, title: ICON_LABELS[iconKey] })
		: createElement('img', { src: IconSource, alt: iconName, width: size, height: size });
};
