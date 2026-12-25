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
import CmsAdmin from "cms/admin";

export default class Admin extends CmsAdmin {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["/cms/admin"];
    }

    static get observedAttributes() {
        return ["data-user", "data-uri"];
    }

    cell(object, key) {
        const x = super.cell(object, key);
        switch (key) {
            case "documentStatus":
                return x?.name;
            case "roles":
                return x.map(y => y.name).join();
        }
        return x;
    }

    field(path, parent) {
        const f = super.field(path, parent);
        if (f.parent?.type === "User" && f.name === "password")
            f.type = "String";
        return f;
    }

    /*
	headers(entitySlug) {
        switch (entitySlug) {
            case "users":
                return ["name", "email"];//, "roles"];
        }
        return super.headers(entitySlug);
    }
	*/

    controlTemplate(field) {
        switch (field.type) {
            case "String":
                switch (field.name) {
                    case "password":
                        return "password";
                }
                break;
        }
        return super.controlTemplate(field);
    }

    formProperties(field, document) {
        const pp = super.formProperties(field, document);

        if (field.type === "User")
            pp.splice(pp.findIndex(([k, _]) => k === "salt"), 5, ["password", null]);

        return pp;
    }
}
