/**
 * React page for the Bouncers (Assignment 2).
 *  1. DISPLAY: a table with id, x, y, size and ySpeed of every Bouncer.
 *  2. ANIMATE: a 500 x 500 canvas; every second the page asks the REST API
 *     for the newest positions (polling) and redraws all Bouncers.
 *     (The server moves them: AdvanceTime.timeStep runs every second.)
 *  3. CHANGE: click Edit, change the values in the form, Save sends PUT.
 *     "New Bouncer" + Save sends POST. Delete sends DELETE.
 * Every request carries "Authorization: Basic ..." because the API is
 * protected (APIGroup or AdmGroup only).
 */
// React itself is imported because Babel turns <tag> into React.createElement(...)
import React, { useState, useEffect, useRef } from "react";
import { createRoot } from "react-dom/client";

// Same origin as this page: /bouncer-ayham/resources/...
const BOUNCERS_URL = "../resources/cst8218.alma0260.bouncergame.entity.bouncer";
const FRAME = 500; // Bouncer.FRAME_WIDTH and FRAME_HEIGHT on the server

/** Builds the headers for a protected request (Week 12, "Calling a Protected REST API"). */
function authHeaders(login) {
    const credentials = btoa(`${login.username}:${login.password}`);
    return {
        Accept: "application/json",
        "Content-Type": "application/json",
        Authorization: `Basic ${credentials}`
    };
}

/** One table row = one Bouncer. The parent decides what Edit does (onEdit). */
function BouncerRow({ bouncer, onEdit, onDelete }) {
    return (
        <tr>
            <td>{bouncer.id}</td>
            <td>{bouncer.x}</td>
            <td>{bouncer.y}</td>
            <td>{bouncer.size}</td>
            <td>{bouncer.ySpeed}</td>
            <td>
                <button type="button" onClick={() => onEdit(bouncer)}>Edit</button>{" "}
                <button type="button" onClick={() => onDelete(bouncer)}>Delete</button>
            </td>
        </tr>
    );
}

/** The canvas. It redraws every time the bouncers array changes. */
function BouncerCanvas({ bouncers }) {
    const canvasRef = useRef(null);

    useEffect(() => {
        const canvas = canvasRef.current;
        const ctx = canvas.getContext("2d");
        ctx.clearRect(0, 0, canvas.width, canvas.height); // 1. clear once

        bouncers.forEach((bouncer) => {                   // 2. draw every Bouncer
            if (bouncer.x == null || bouncer.y == null) {
                return;
            }
            const size = bouncer.size ?? 50;
            const r = size / 2;                   // radius, e.g. size 60 -> r 30
            // The server moves the POINT (x, y) between the walls 0 and 500
            // (Assignment 1 rule). If we drew the ball centred on that point,
            // half of it would go outside the frame at 0 and 500. So we map
            // 0..500 onto r..(500 - r): the ball's edge just touches the frame.
            //   x = 0   -> drawX = r          (left edge at 0)
            //   y = 500 -> drawY = 500 - r    (bottom edge at 500)
            const drawX = r + bouncer.x * (FRAME - 2 * r) / FRAME;
            const drawY = r + bouncer.y * (FRAME - 2 * r) / FRAME;
            ctx.fillStyle = "blue";
            ctx.beginPath();
            ctx.arc(drawX, drawY, r, 0, 2 * Math.PI);
            ctx.fill();
            ctx.fillStyle = "white";
            ctx.fillText(String(bouncer.id), drawX - 3, drawY + 3);
        });
    }, [bouncers]);

    return <canvas id="bouncerCanvas" ref={canvasRef} width={FRAME} height={FRAME} />;
}

/** The form under the list. It only shows the draft; the parent owns it. */
function EditForm({ draft, onChange, onSubmit, onCancel }) {
    return (
        <form onSubmit={onSubmit}>
            <fieldset>
                <legend>{draft.id == null ? "New Bouncer" : `Edit Bouncer ${draft.id}`}</legend>
                {["x", "y", "size", "ySpeed"].map((field) => (
                    <div key={field}>
                        <label htmlFor={field}>{field}</label>
                        <input id={field} type="number" value={draft[field] ?? ""}
                               onChange={(event) => onChange(field, event.target.value)} />
                    </div>
                ))}
                <button type="submit">Save</button>{" "}
                <button type="button" onClick={onCancel}>Cancel</button>
            </fieldset>
        </form>
    );
}

/** The whole page. It holds the state: login, bouncers, draft, message. */
function BouncerPage() {
    const [login, setLogin] = useState(null);       // null = not logged in yet
    const [username, setUsername] = useState("apiuser");
    const [password, setPassword] = useState("");
    const [bouncers, setBouncers] = useState([]);   // refreshed data from the API
    const [draft, setDraft] = useState(null);       // work in progress (edit form)
    const [message, setMessage] = useState("");     // result of the last Save/Delete
    const [loadError, setLoadError] = useState("");  // result of the last poll

    // POLLING EFFECT (Week 12, appendix A1): load now, then again 1 s after each answer.
    useEffect(() => {
        if (login == null) {
            return;
        }
        let stopped = false;
        let timerId;

        async function poll() {
            try {
                const response = await fetch(BOUNCERS_URL, { headers: authHeaders(login) });
                if (!response.ok) {
                    throw new Error(`HTTP ${response.status}`);
                }
                const data = await response.json();
                if (!stopped) {
                    data.sort((a, b) => a.id - b.id); // same row order every time
                    setBouncers(data);
                    setLoadError("");
                }
            } catch (error) {
                if (!stopped) {
                    // 401 = wrong user/password, 403 = right user but wrong group
                    setLoadError(`Loading failed: ${error.message}`);
                }
            } finally {
                if (!stopped) {
                    timerId = setTimeout(poll, 1000);
                }
            }
        }

        poll();

        return () => {            // CLEANUP: stop the timer when login changes or page closes
            stopped = true;
            clearTimeout(timerId);
        };
    }, [login]);

    function handleLogin(event) {
        event.preventDefault();
        setLogin({ username, password });
    }

    function handleEdit(bouncer) {
        setDraft({ ...bouncer });     // a COPY, so typing does not change the list
    }

    function handleNew() {
        setDraft({ id: null, x: 100, y: 100, size: 40, ySpeed: 0 });
    }

    function handleFieldChange(field, value) {
        setDraft({ ...draft, [field]: value === "" ? null : Number(value) });
    }

    // SAVE: PUT /{id} for an existing Bouncer, POST for a new one.
    async function handleSubmit(event) {
        event.preventDefault();
        const isNew = draft.id == null;
        const url = isNew ? BOUNCERS_URL : `${BOUNCERS_URL}/${draft.id}`;
        const body = { x: draft.x, y: draft.y, size: draft.size, ySpeed: draft.ySpeed };
        if (!isNew) {
            body.id = draft.id;
        }
        const response = await fetch(url, {
            method: isNew ? "POST" : "PUT",
            headers: authHeaders(login),
            body: JSON.stringify(body)
        });
        if (response.ok) {
            setMessage(isNew ? "Bouncer created (201)." : "Bouncer saved (200).");
            setDraft(null);
        } else {
            // 400 = a value is out of range (e.g. y = 600)
            setMessage(`Save failed: HTTP ${response.status}`);
        }
    }

    async function handleDelete(bouncer) {
        const response = await fetch(`${BOUNCERS_URL}/${bouncer.id}`, {
            method: "DELETE",
            headers: authHeaders(login)
        });
        setMessage(response.ok ? `Bouncer ${bouncer.id} deleted (204).` : `Delete failed: HTTP ${response.status}`);
    }

    if (login == null) {
        return (
            <form onSubmit={handleLogin}>
                <h1>Bouncers - React</h1>
                <p>Choose apiuser (APIGroup) or admin (AdmGroup), then type its password.</p>
                <div><label htmlFor="username">User</label>
                    {/* Only these two users may use the REST API, so the user is picked from a list, not typed. */}
                    <select id="username" value={username} onChange={(e) => setUsername(e.target.value)}>
                        <option value="apiuser">apiuser (APIGroup)</option>
                        <option value="admin">admin (AdmGroup)</option>
                    </select></div>
                <div><label htmlFor="password">Password</label>
                    <input id="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} /></div>
                <button type="submit">Log in</button>
            </form>
        );
    }

    return (
        <div>
            <h1>Bouncers - React</h1>
            <p>Logged in as <b>{login.username}</b>{" "}
                <button type="button" onClick={() => { setLogin(null); setBouncers([]); setMessage(""); }}>Log out</button></p>
            {loadError && <p className="error">{loadError}</p>}
            {message && <p id="message" className={message.includes("failed") ? "error" : ""}>{message}</p>}
            <div className="row">
                <div>
                    <table>
                        <thead>
                            <tr><th>id</th><th>x</th><th>y</th><th>size</th><th>ySpeed</th><th></th></tr>
                        </thead>
                        <tbody>
                            {bouncers.map((record) => (
                                <BouncerRow key={record.id} bouncer={record}
                                            onEdit={handleEdit} onDelete={handleDelete} />
                            ))}
                        </tbody>
                    </table>
                    <button type="button" onClick={handleNew}>New Bouncer</button>
                    {draft && <EditForm draft={draft} onChange={handleFieldChange}
                                        onSubmit={handleSubmit} onCancel={() => setDraft(null)} />}
                </div>
                <BouncerCanvas bouncers={bouncers} />
            </div>
        </div>
    );
}

const container = document.getElementById("root");
const root = createRoot(container);
root.render(<BouncerPage />);
