async function refresh() {
    const state = await (await fetch('/api/user')).json();
    document.querySelector('#status').textContent = state.message;
}

function display({message, data}) {
    if (!data) return message;
    if (Array.isArray(data)) return data.map(f => f.fileId+' · '+f.fileName+' · '+f.fileSize+' B').join('\n') || '暂无文件';
    return [message, ...Object.entries(data).map(([k,v])=>k+'='+v)].join('\n');
}

async function bind(name) {
    const section = name==='user' ? document.querySelector('#account') : document.createElement('section');
    if (name!=='user') {
        section.innerHTML = await (await fetch(name+'.html')).text();
        document.querySelector('main').append(section);
    }
    const form = section.querySelector('form'), out = section.querySelector('pre');
    form.onsubmit = async e => {
        e.preventDefault();
        const data = new FormData(form);
        const action = e.submitter?.value || 'login';
        if (name === 'user') {
            if (action === 'logout') { data.delete('username'); data.delete('password'); }
            data.set('action',action);
        }
        try {
            const options = name==='manage' ? {} : {method:'POST',body:name==='upload'?data:new URLSearchParams(data)};
            const r = await fetch('/api/'+name,options);
            if (name==='download' && r.ok) {
                const a = document.createElement('a');
                a.href = URL.createObjectURL(await r.blob());
                a.download = decodeURIComponent(r.headers.get('Content-Disposition').split("''")[1]);
                a.click();
                setTimeout(()=>URL.revokeObjectURL(a.href),30000);
                out.textContent='已请求保存';
                return;
            }
            const result = await r.json();
            if (name==='user' && r.ok && action!=='register') {
                document.querySelectorAll('pre').forEach(p=>p.textContent='');
                document.querySelectorAll('form').forEach(f=>f.reset());
            }
            out.textContent=display(result);
            if (name==='user' || r.status===401) await refresh();
        } catch (err) { out.textContent='请求失败，请检查服务。'+err.message; }
    };
}
async function start() {
    await bind('user');
    await refresh();
    for (const name of ['upload','manage','share','download']) await bind(name);
}
start().catch(() => {
    document.querySelector('#status').textContent='加载失败，请检查 Main 是否正在运行';
});
