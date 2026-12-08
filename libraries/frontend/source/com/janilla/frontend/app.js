/*
 * Copyright (c) 2024, 2026, Diego Schivo. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Diego Schivo designates
 * this particular file as subject to the "Classpath" exception as
 * provided by Diego Schivo in the LICENSE file that accompanied this
 * code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Diego Schivo, diego.schivo@janilla.com or visit
 * www.janilla.com if you need additional information or have any questions.
 */
import WebComponent from "./web-component.js";

export default class App extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["app"];
    }

    static get observedAttributes() {
        return [];
    }

    get baseInput() {
        return { basePath: this.customEnv.basePath }
    }

    get currentPath() {
        const x = location.pathname.substring(this.customEnv.basePath.length);
        return x !== "" ? x : "/";
    }

    connectedCallback() {
        this.customEnv ??= JSON.parse(this.dataset.env);
        WebComponent.basePath = this.customEnv.basePath;

        super.connectedCallback();

        this.serverState = (() => {
            const el = this.children.length === 1 ? this.firstElementChild : null;
            const s = el?.matches('[type="application/json"]') ? JSON.parse(el.text) : null;
            if (s !== null)
                el.remove();
            return s;
        })();

        if (!history.state || this.serverState)
            history.replaceState({}, "");

        const s = this.customState;
        this.addEventListener("click", s.clickHandler = (x => this.handleClick(x)));
        addEventListener("popstate", this.handlePopState);
    }

    disconnectedCallback() {
        const s = this.customState;
        this.removeEventListener("click", s.clickHandler);
        removeEventListener("popstate", this.handlePopState);

        super.disconnectedCallback();
    }

    async updateDisplay() {
        const s = this.customState;
        const ss = this.serverState;

        if (ss?.error?.code === 404)
            s.notFound = true;

        await this.updateDisplaySite();
    }

    async updateDisplaySite() {
        this.appendChild(this.interpolateDom({
            ...this.baseInput,
            $template: "",
            site: { $template: this.customState.notFound ? "not-found" : "page" }
        }));
    }

    handleClick(event) {
        if (event.defaultPrevented)
            return;

        const a = event.target.shadowRoot
            ? event.composedPath().find(x => x instanceof Element && x.matches("a"))
            : event.target.closest("a");
        const u = a?.href && !a.getAttribute("href").startsWith("#") && !a.target ? new URL(a.href) : null;
        if (u?.origin === location.origin) {
            event.preventDefault();
            this.navigateTo(u);
        }
    }

    handlePopState = () => {
        // console.log("handlePopState", location.href, JSON.stringify(history.state));
        this.navigateTo();
    }

    navigateTo(url, state = {}) {
        const u = typeof url === "string"
            ? new URL(url, url.startsWith("/") ? location.href : undefined)
            : url;

        if (u?.pathname !== location.pathname)
            window.scrollTo(0, 0);

        if (u) {
            history.pushState(state, "", u.pathname + u.search);
            dispatchEvent(new Event("statepushed"));
        }

        this.serverState = {};
        delete this.customState.notFound;
        this.requestDisplay(0);
    }

    notFound() {
        this.customState.notFound = true;
        this.requestDisplay(0);
    }
}
