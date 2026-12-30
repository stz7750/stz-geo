/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : olUtil.js
 * 📁 PACKAGE  : stz-altas-
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 15.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 *   -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 *   - DATE : 2026/10/15 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
import FullScreen from 'ol/control/FullScreen';
import { defaults as defaultControls } from 'ol/control/defaults';
import { defaults as defaultInteractions } from 'ol/interaction/defaults';
import {Overlay} from "ol";
import OverviewMap from "ol/control/OverviewMap";
import MousePosition from "ol/control/MousePosition";

export class OlUtil {
	static addFullScreen(map) {
		const control = new FullScreen();
		map.addControl(control);
		return control;
	}

	/**
	 * @description 지도에 오버레이 추가
	 * @param map
	 * @param options
	 * @param position
	 * @returns {Overlay|null}
	 */
	static addOverlay(map, options = {}, position) {
		const { element, positioning = 'bottom-center', stopEvent = false, offset, autoPan } = options;
		if (!map || !element) return null;
		const overlay = new Overlay({
			element,
			positioning,
			stopEvent,
			offset,
			autoPan,
		});
		if (position) this.setOverlayPosition(overlay, position);
		map.addOverlay(overlay);
		return overlay;
	}

	/**
	 * @description 오버레이 위치 설정
	 * @param overlay
	 * @param position
	 * @return void
	 */
	static setOverlayPosition(overlay, position) {
		if (!overlay) return;
		overlay.setPosition(position);
	}

	/**
	 * @description 지도에서 오버레이 제거
	 * @param map
	 * @param overlay
	 * @return void
	 */
	static removeOverlay(map, overlay) {
		if (!map || !overlay) return;
		map.removeOverlay(overlay);
	}

	/**
	 * @description 지도 줌 레벨 설정
	 * @param map
	 * @param zoom
	 * @return void
	 */
	static setZoom(map, zoom) {
		if (!map) return;
		if (zoom == null) zoom = this.defaultZoom;
		if (zoom < 0) zoom = 0;
		map.getView().setZoom(zoom);
	}

	/**
	 * @description 지도 중심 좌표 및 줌 레벨 설정
	 * @param map
	 * @param center
	 * @param zoom
	 * @return void
	 */
	static setCenterAndZoom(map, center, zoom) {
		if (!map) return;
		this.setCenter(map, center);
		this.setZoom(map, zoom);
	}

	/**
	 * @description 지도 중심 좌표 설정
	 * @param map
	 * @param center
	 * @return void
	 */
	static setCenter(map, center) {
		if (!map) return;
		if (!center || center.length !== 2) center = this.defaultCenter;
		map.getView().setCenter(center);
	}

	/**
	 * @description 지도에 기본 컨트롤 추가
	 * @param map
	 * @return void
	 */
	static setDefaultControls(map) {
		if (!map) return;
		map.getControls().extend(defaultControls().getArray());
	}

	/**
	 * @description 지도에 기본 인터랙션 추가
	 * @param map
	 */
	static setDefaultInteractions(map) {
		if (!map) return;
		map.getInteractions().extend(defaultInteractions().getArray());
	}

	/**
	 * @description 지도에서 인터랙션 제거
	 * @param map
	 * @param interaction
	 * @return void
	 */
	static removeInteraction(map, interaction) {
		if (!map || !interaction) return;
		map.removeInteraction(interaction);
	}

	/**
	 * @description 지도에 컨트롤 추가
	 * @param map
	 * @param control
	 * @return void
	 */
	static addControl(map, control) {
		if (!map || !control) return;
		map.addControl(control);
	}

	static removeControl(map, control) {
		if (!map || !control) return;
		map.removeControl(control);
	}

	static removeFullScreenControl(map, options = {}) {
		if (!map) return null;

		const { controlKey = this.defaultFullScreenControlKey } = options;
		const control = map.get?.(controlKey);
		if (!control) return null;

		this.removeControl(map, control);
		map.set(controlKey, null);
		return control;
	}

	/**
	 * @description 지도에 마우스 위치 컨트롤 추가
	 * @param map
	 * @param options
	 * @returns {*}
	 */
	static addMousePositionControl(map, options = {}) {
		if (!map) return;
		const { projection = 'EPSG:4326', coordinateFormat, className = 'ol-mouse-position', target = null, placeholder, wrapX } = options;
		const control = new MousePosition({
			projection,
			coordinateFormat,
			className,
			target,
			placeholder,
			wrapX,
		});
		this.addControl(map, control);
		return control;
	}

	static addOverviewMap(map, options = {}) {
		if (!map) return null;

		const { className, layers, collapseLabel, label, collapsed = false, collapsible = false, target = null } = options;

		const control = new OverviewMap({
			className,
			layers,
			collapseLabel,
			label,
			collapsed,
			collapsible,
			target,
		});

		this.addControl(map, control);
		return control;
	}
}