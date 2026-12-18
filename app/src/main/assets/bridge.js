(function(){
  if(!window.NurAndroid||window.__nurBridge) return;
  window.__nurBridge=1;
  var B=window.NurAndroid, KEY='nur_v3', on=false;
  function say(m){ try{B.toast(m)}catch(e){} }
  function b64(s){
    var by=new TextEncoder().encode(s), out='', i;
    for(i=0;i<by.length;i+=8192){ out+=String.fromCharCode.apply(null,by.subarray(i,i+8192)); }
    return btoa(out);
  }
  function setOn(v){
    on=v; try{B.keepScreenOn(v)}catch(e){}
    var b=document.getElementById('fWake'); if(b) b.classList.toggle('on',v);
  }
  function wrap(id,fn){
    var el=document.getElementById(id); if(!el) return;
    var old=el.onclick;
    el.onclick=function(e){ fn(); return old?old.call(this,e):undefined; };
  }
  ['heroFocus','mFocus','bRnd'].forEach(function(id){ wrap(id,function(){setOn(true)}) });
  wrap('fX',function(){setOn(false)});
  var fw=document.getElementById('fWake');
  if(fw) fw.onclick=function(){ setOn(!on); say(on?'Ekran sönməyəcək':'Ekran kilidi açıldı'); };
  var ex=document.getElementById('bExp');
  if(ex) ex.onclick=function(){
    var raw=localStorage.getItem(KEY)||'{}';
    var r;
    try{ r=B.saveFile('nur-dualar.json','application/json',b64(raw)); }
    catch(e){ r='error:'+e; }
    say(r.indexOf('error:')===0?('Yadda saxlanmadı: '+r):('Yadda saxlanıldı: '+r));
  };
  var row=document.querySelector('#modal .row');
  if(row&&!document.getElementById('mShare')){
    var sb=document.createElement('button');
    sb.className='btn'; sb.id='mShare'; sb.textContent='↗ Paylaş';
    sb.onclick=function(){
      var g=function(i){ var e=document.getElementById(i); return e?e.textContent:'' };
      B.share(g('mTitle')+'\n\n'+g('mLat')+'\n\nMənası: '+g('mMn')+'\n\nMənbə: '+g('mSrc'));
    };
    row.appendChild(sb);
  }
  document.addEventListener('visibilitychange',function(){ if(document.hidden) setOn(false); });
})();
