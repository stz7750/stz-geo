/*
 * Copyright (c) 2024. &copy; STZ. All rights reserved
 */

/**
 *packageName    : stz-
 * fileName       : useIsMoblie.js
 * author         : stz
 * date           : 10/14/24
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 10/14/24        stz       최초 생성
 */
import { useState, useEffect } from 'react';

// 모바일 여부를 판단하는 커스텀 훅 (아이패드 포함)
const useIsMobile = () => {
	const [isMobile, setIsMobile] = useState(false);

	useEffect(() => {
		const mediaQuery = window.matchMedia('(max-width: 1024px)');

		const checkMobile = () => {
			// 아이패드나 기타 모바일 기기를 감지하는 로직 추가
			const isIPad = navigator.userAgent.includes('iPad');
			const isIPhone = navigator.userAgent.includes('iPhone');
			const isAndroid = navigator.userAgent.includes('Android');
			const isMobileDevice = isIPad || isIPhone || isAndroid;

			// 화면 크기가 1024px 이하이거나, 모바일 기기일 경우 true
			setIsMobile(mediaQuery.matches || isMobileDevice);
		};

		checkMobile(); // 초기 체크

		const handleResize = () => {
			checkMobile();
		};

		mediaQuery.addEventListener('change', handleResize);

		return () => {
			mediaQuery.removeEventListener('change', handleResize);
		};
	}, []);

	return isMobile;
};

export default useIsMobile;
