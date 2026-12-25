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
import WebComponent from "base/web-component";

export default class AdminArray extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["admin-array"];
    }

    static get observedAttributes() {
        return ["data-array-key", "data-path", "data-updated-at"];
    }

    connectedCallback() {
        super.connectedCallback();
        this.addEventListener("change", this.handleChange);
        this.addEventListener("click", this.handleClick);
    }

    disconnectedCallback() {
        super.disconnectedCallback();
        this.removeEventListener("change", this.handleChange);
        this.removeEventListener("click", this.handleClick);
    }

    async updateDisplay() {
        const f = this.closest("admin-edit").field(this.dataset.path);
        const s = this.customState;
        s.nextKey ??= f.data?.length ?? 0;
        s.items ??= Array.from({ length: s.nextKey }, (_, i) => ({
            key: i,
            expand: false
        }));
        this.appendChild(this.interpolateDom({
            $template: "",
            label: this.dataset.label,
            items: f.data?.map((x, i, xx) => ({
                $template: "item",
                title: x.$type.split(/(?=[A-Z])/).join(" "),
                options: (() => {
                    const oo = [];
                    oo.push({ text: "\u2026" });
                    if (i > 0)
                        oo.push({
                            value: "move-up",
                            text: "Move Up"
                        });
                    if (i < xx.length - 1)
                        oo.push({
                            value: "move-down",
                            text: "Move Down"
                        });
                    oo.push({
                        value: "remove",
                        text: "Remove"
                    });
                    return oo;
                })().map((y, j) => ({
                    $template: "option",
                    ...y,
                    selected: j === 0
                })),
                checked: s.items[i].expand,
                field: {
                    //$template: "upload",
                    $template: f.elementTypes[0] === "Long" ? "upload" : "fields",
                    path: `${this.dataset.path}.${i}`,
                    updatedAt: this.dataset.updatedAt,
                    arrayKey: s.items[i].key
                }
            })),
            dialog: s.dialog ? {
                $template: "dialog",
                types: f.elementTypes.map(x => ({
                    $template: "type",
                    label: x.split(/(?=[A-Z])/).join(" "),
                    value: x,
                    checked: false
                }))
            } : null
        }));
    }

    handleChange = event => {
        const el = event.target;
        const a = this.closest("admin-edit");
        const f = a.field(this.dataset.path);
        const s = this.customState;
        if (el.matches(".array-action-select")) {
            event.stopPropagation();
            a.syncDocument();
            const li = el.closest("li");
            const i = Array.prototype.indexOf.call(li.parentElement.children, li);
            const swap = (oo, i1, i2) => [oo[i1], oo[i2]] = [oo[i2], oo[i1]];
            switch (el.value) {
                case "move-down":
                    swap(f.data, i, i + 1);
                    swap(s.items, i, i + 1);
                    break;
                case "move-up":
                    swap(f.data, i, i - 1);
                    swap(s.items, i, i - 1);
                    break;
                case "remove":
                    f.data.splice(i, 1);
                    s.items.splice(i, 1);
                    break;
            }
            this.requestDisplay(0);
            this.dispatchEvent(new CustomEvent("documentchanged", { bubbles: true }));
        } else if (s.dialog && el.matches('[type="radio"]')) {
            event.stopPropagation();
            delete s.dialog;
            this.shadowClosest("admin-element").initField(f);
            f.data.push({ $type: el.value });
            s.items.push({
                key: s.nextKey++,
                expand: true
            });
            this.requestDisplay(0);
            this.dispatchEvent(new CustomEvent("documentchanged", { bubbles: true }));
        } else if (el.matches('[type="checkbox"]:not([name])')) {
            event.stopPropagation();
            const li = el.closest("li");
            const i = Array.prototype.indexOf.call(li.parentElement.children, li);
            s.items[i].expand = el.checked;
        }
    }

    handleClick = event => {
        const el = event.target.closest("button");
        if (!el)
            return;

        event.stopPropagation();

        const s = this.customState;
        switch (el.name) {
            case "add":
                const a = this.closest("admin-edit");
                const f = a.field(this.dataset.path);
                if (f.elementTypes.length === 1) {
                    a.syncDocument();
                    this.shadowClosest("admin-element").initField(f);
                    f.data.push({ $type: f.elementTypes[0] });
                    s.items.push({
                        key: s.nextKey++,
                        expand: true
                    });
                    this.dispatchEvent(new CustomEvent("documentchanged", { bubbles: true }));
                } else
                    s.dialog = true;
                break;
            case "close":
                delete s.dialog;
                break;
            case "collapse-all":
                s.items.forEach(x => x.expand = false);
                break;
            case "show-all":
                s.items.forEach(x => x.expand = true);
                break;
        }
        this.requestDisplay();
    }
}
