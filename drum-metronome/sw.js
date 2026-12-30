const CACHE='drum-metronome-v9';
const FILES=['./','index.html','manifest.webmanifest','fonts/barlow-condensed-latin-600-normal.woff2','fonts/barlow-condensed-latin-800-normal.woff2','icons/icon-192.png','icons/icon-512.png','icons/apple-touch-icon.png','privacy.html',...[1,2,3,4,5,6,7,8,9,10,11,12].flatMap(n=>['ko-f','ko-m','en-f','en-m'].map(v=>`voice/${v}/${n}.wav`))];
self.addEventListener('install',e=>{e.waitUntil(caches.open(CACHE).then(c=>c.addAll(FILES)).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{
  if(e.request.method!=='GET')return;
  const nav=e.request.mode==='navigate';
  e.respondWith(
    // Pages: try the network first so updates arrive, fall back to the cache offline.
    nav?fetch(e.request).then(r=>{const c=r.clone();caches.open(CACHE).then(x=>x.put('index.html',c));return r}).catch(()=>caches.match('index.html'))
       :caches.match(e.request).then(r=>r||fetch(e.request))
  );
});
