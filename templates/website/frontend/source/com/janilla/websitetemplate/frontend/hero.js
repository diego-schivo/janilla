/*
 * MIT License
 *
 * Copyright (c) 2018-2026 Payload CMS, LLC <info@payloadcms.com>
 * Copyright (c) 2024-2026 Diego Schivo
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
import WebComponent from "base/web-component";

export default class Hero extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["hero"];
    }

    static get observedAttributes() {
        return [];
    }

    async updateDisplay() {
        const a = this.closest("app-element");
        const d = this.closest(".page").findData(this.dataset.path);

        this.appendChild(this.interpolateDom({
            $template: "",
			...d,
            background: d.media ? `background-image: url("${d.media.uri}")` : null,
            richText: d.richText, //.replace(/\${href\('(.*?)'\)}/g, `${a.customEnv.basePath}$1`),
            links: d.links?.length ? {
                $template: "links",
                items: d.links.map(x => ({
                    ...a.baseInput,
                    $template: "link",
                    ...x,
                    document: x.type.name === "REFERENCE" ? `${x.document.$type}:${x.document.slug}` : null,
                    href: x.type.name === "CUSTOM"
                        ? (x.uri?.startsWith("/") ? `${a.customEnv.basePath}${x.uri}` : x.uri)
                        : null,
                    target: x.newTab ? "_blank" : null,
                    class: `button ${x.appearance?.name === "OUTLINE" ? "secondary" : "primary"}`
                }))
            } : null
        }));
    }
}
