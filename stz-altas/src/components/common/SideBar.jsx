/**
 * packageName    : PPPP-
 * fileName       : SideBar.js
 * author         : stz
 * date           : 24. 12. 4.
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 24. 12. 4.        stz       최초 생성
 */
import React, { useEffect, useRef, useState } from 'react';
import { FaMinus, FaMoon, FaPlus, FaSun, FaThumbtack } from 'react-icons/fa';
import { StzUtils as stzUtil } from 'stzutil-js/browser';
import useIsMobile from '../../hooks/useIsMoblie.js';
import { Link, useNavigate } from 'react-router-dom';
import { makeIcon } from './makeMenuIcon.js';
import menuOpen from '../assets/images/menuOpen.svg';
import menuClose from '../assets/images/menuClose.svg';
import logout from '../assets/images/logout.svg';

const SideBar = ({ data, setIsDarkMode, isDarkMode }) => {
	const [menuData, setMenuData] = useState([]);
	const [expandedMenus, setExpandedMenus] = useState({});
	const [selectedMenu, setSelectedMenu] = useState(null); // 선택된 메뉴 상태
	const isMobile = useIsMobile();
	const [isOpen, setIsOpen] = useState(!false);
	const navigate = useNavigate();
	const sidebarRef = useRef(null);
	const [isFixed, setIsFixed] = useState(false); // 고정 상태 관리
	const [fixedTop, setFixedTop] = useState(0); // 고정된 위치 저장

	useEffect(() => {
		if (data) {
			const menuTree = stzUtil.buildTree(data, 'menuId', 'parentMenuId');
			setMenuData(menuTree);
		}
		const handleScroll = () => {
			if (isFixed) return;
			if (sidebarRef.current) {
				sidebarRef.current.style.top = `${window.scrollY}px`;
			}
		};

		window.addEventListener('scroll', handleScroll);
		return () => {
			window.removeEventListener('scroll', handleScroll);
		};
	}, [data, isFixed]);

	const toggleMenu = menuId => {
		setExpandedMenus(prev => ({
			...prev,
			[menuId]: !prev[menuId],
		}));
	};

	const toggleTheme = () => {
		setIsDarkMode(prev => !prev);
		document.body.className = isDarkMode ? 'stz-light-mod' : 'stz-dark-mod';
	};

	const handleMenuClick = menuId => {
		setSelectedMenu(menuId);
	};

	const handlePinClick = () => {
		if (!isFixed) {
			setFixedTop(window.scrollY); // 현재 스크롤 위치 저장
		}
		setIsFixed(!isFixed);
	};

	const renderMenu = menu => {
		return menu.map(item => (
			<li
				key={item.menuId}
				className={`menu-item ${selectedMenu === item.menuId ? 'selected' : ''}`}
				onClick={() => handleMenuClick(item.menuId)}
			>
				<div className="menu-header" onClick={() => toggleMenu(item.menuId)}>
					<span className="icon">
						{item.iconNm ? makeIcon({ iconName: item.iconNm, type: 'REACT' }) : <img src={menuClose} />}
					</span>
					{!isMobile && <span className="menu-text">&nbsp;{item.menuName}</span>}
					{item.children.length > 0 && (
						<span
							className="toggle-icon"
							onClick={e => {
								e.stopPropagation();
								toggleMenu(item.menuId);
							}}
						>
							{expandedMenus[item.menuId] ? <FaMinus /> : <FaPlus />}
						</span>
					)}
				</div>
				{item.children.length > 0 && (
					<ul className={`submenu ${expandedMenus[item.menuId] ? 'open' : ''}`}>
						{item.children.map(child => (
							<li key={child.menuId} className="submenu-item" style={{ height: '44px' }}>
								<div className="submenu-header">
									{child.iconNm ? makeIcon({ iconName: child.iconNm, type: 'REACT' }) : <img src={menuOpen} />}
									<Link to={`/${child.menuPath}`} className="menu-link">
										{!isMobile && <span className="menu-text">&nbsp;{child.menuName}</span>}
									</Link>
								</div>
							</li>
						))}
					</ul>
				)}
			</li>
		));
	};

	return (
		<div
			ref={sidebarRef}
			className={`sidebar ${isOpen ? 'open' : 'collapsed'} ${isFixed ? 'fixed' : ''}`}
			style={{ top: isFixed ? `${fixedTop}px` : '0', transition: 'top 0.3s ease' }}
		>
			<div className="sidebar-title d-flex justify-content-between">
				<h1 style={{ textAlign: 'center' }} className={'flex-grow-1'}>
					<img src="https://stz-nas.myqnapcloud.com/assets/images/mainIcon.svg" alt="Icon" />
				</h1>
				<div onClick={handlePinClick} style={{ cursor: 'pointer', marginRight: '10px', width: '30px' }}>
					{isFixed ? <FaThumbtack style={{ color: 'green' }} /> : <FaThumbtack style={{ color: 'gray' }} />}
				</div>
			</div>
			<div className="sidebar-menu">
				<ul>
					{renderMenu(menuData)}
					<li className="menu-item border-top">
						<div
							className="menu-header border-top"
							onClick={() => navigate('/logout')} // 로그아웃 클릭 시 navigate 사용
							style={{ cursor: 'pointer' }}
						>
							<img src={logout} alt="logout" />
							<span>&nbsp;Log Out</span>
						</div>
					</li>
					{/* 테마 전환 버튼 */}
					<li className="menu-item">
						<div className="menu-header border-top" onClick={toggleTheme} style={{ cursor: 'pointer' }}>
							{isDarkMode ? <FaSun /> : <FaMoon />}
							<span>&nbsp;{isDarkMode ? 'Light Mode' : 'Dark Mode'}</span>
						</div>
					</li>
				</ul>
			</div>
		</div>
	);
};

export default React.memo(SideBar);
