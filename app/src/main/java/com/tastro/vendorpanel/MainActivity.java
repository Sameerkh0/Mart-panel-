package com.tastro.vendorpanel;

import android.app.Activity;
import android.app.Dialog;
import android.webkit.WebChromeClient;
import android.webkit.ValueCallback;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.util.Base64;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;
    private WebView printWebView;

    // ====== HAR NAYE RESTAURANT KE LIYE BAS YE SETTINGS BADLEIN ======
    private static final String GROUP_ID = "-1006037021589";
    private static final String RESTAURANT_NAME = "SAJILO MART";
    private static final String RESTAURANT_ADDRESS = "Dubai";
    private static final String RESTAURANT_TRN = "100458921000003";
    private static final String OWNER_PHONE = "";
    private static final String RIDERS_JS = "[]";
    // ===================================================================

    private static final String GROUP_URL = "https://" + "web.telegram.org/k/#" + GROUP_ID.replaceFirst("^-100", "-");
    private static final String MANAGE_HTML =
        "<!doctype html><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>\n" +
        "<style>\n" +
        ".g{background:#fff!important;color:#15803d!important;border:2px solid #15803d!important}.g.done{background:#15803d!important;color:#fff!important}body{margin:0;padding:14px;background:#f6f4ef;font:16px sans-serif;color:#1c1917}input,button{box-sizing:border-box;width:100%;font:inherit;padding:12px;margin:5px 0;border-radius:12px;border:1px solid #ccc;background:#fff;color:#1c1917}\n" +
        "button{font-weight:700}[hidden]{display:none!important}.g{background:#15803d;color:#fff}.x{color:#b91c1c;border:2px solid #b91c1c}.c{background:#fff;border-radius:16px;padding:14px;margin:12px 0}.big{padding:30px;font-size:19px}.two{display:grid;grid-template-columns:1fr 1fr;gap:8px}\n" +
        ".sw{width:66px;height:34px;border-radius:99px;border:0;background:#9ca3af;position:relative;padding:0;margin:0;float:right}.sw:after{content:'';position:absolute;top:3px;left:3px;width:28px;height:28px;border-radius:50%;background:#fff}.sw.on{background:#16a34a}.sw.on:after{left:35px}#m{color:#1d4ed8;font-weight:700;text-align:center;position:sticky;top:0;background:#f6f4ef}\n" +
        "@media (min-width:700px){body{max-width:640px;margin:0 auto}#home:not([hidden]){display:grid;grid-template-columns:1fr 1fr;gap:12px}button{cursor:pointer}}</style>\n" +
        "<button id='back'>← Back</button><h2 id='title'>⚙️ Manage App</h2><div id='m'></div>\n" +
        "<div class='c' id='login' hidden><b>Admin Login</b><input id='au' type='hidden'><input id='ap' type='password' placeholder='App password (MENU_KEY)'><button class='g' id='go'>Login</button></div>\n" +
        "<div id='home' hidden><button class='c big' data-go='menu'>🛒 Add Item</button><button class='c big' data-go='feat'>🧩 App Features</button></div>\n" +
        "<div id='feat' hidden><button data-go='gstv'>🧾 VAT & Delivery</button><button data-go='promo'>🎟️ Promo Codes</button><button data-go='ban'>🖼️ Banner Add</button><button data-go='rid'>🛵 Add Rider</button><button data-go='upiv'>📲 Add Payment Link</button><button data-go='rep'>📊 Add Report</button><button data-go='sup'>🎧 Support Team</button><button data-go='soc'>📱 Add Social Media</button><button data-go='tmr' id='tmrb'>⌚ Order Auto Delete</button><div class='c'><button class='sw' id='open' aria-label='Mart on or off'></button><b>🏪 Mart <span id='openTxt'></span></b></div></div>\n" +
        "<div id='tmr' hidden><div class='c'><b>🕚 Fix time (roz sab orders)</b><input id='tt' type='time' value='23:00'><button class='g' id='tfix'>Fix time lagao</button></div><div class='c'><b>⌚ Har order ke time se</b><input id='th' type='number' min='0' max='24' placeholder='Ghante (0-24)'><input id='tm' type='number' min='0' max='59' placeholder='Minute (0-59)'><button class='g' id='taft'>Timer lagao</button></div><button id='toff'>Auto delete band karo</button><div id='tmsg' style='font-weight:700;text-align:center'></div></div><div id='gstv' hidden class='c'>VAT %<input id='gst' type='number'><b>Base fare (km / AED)</b><div class='two'><input id='bkm' type='number' placeholder='Km'><input id='bfare' type='number' placeholder='AED'></div><b>Per km AED</b><input id='pkm' type='number' placeholder='AED per km'><b>Shop lat, lng</b><input id='ll' placeholder='25.2697, 55.3095'><button class='g' id='s1'>Save</button></div>\n" +
        "<div id='promo' hidden class='c'><button class='sw' id='sw' aria-label='Promo on off'></button><b>Promo Code</b><input id='code' placeholder='Example: SAVE10 = 10% off'><button class='g' id='s2'>Save Code</button></div>\n" +
        "<div id='ban' hidden></div>\n" +
        "<div id='rid' hidden class='c'>Tap a box and enter the WhatsApp number.<div class='two' id='riders'></div><button class='g' id='s4'>Save Riders</button></div>\n" +
        "<div id='upiv' hidden><div class='c' id='lock'><b id='lockTxt'></b><input id='pw' type='password' placeholder='Password'><button class='g' id='unlock'>Continue</button></div><div id='upiform' hidden><div class='c'><b>Add Payment Link</b><input id='upi' placeholder='https://payment link'><button class='g' id='s5'>Save Payment Link</button></div><div class='c'><b>Change Password</b><input id='npw' type='password' placeholder='New password'><button id='s7p'>Change Password</button></div></div></div>\n" +
        "<div id='rep' hidden class='c'>Owner WhatsApp number. Then use the Report button on the panel.<input id='own' type='tel' placeholder='10 digit number'><button class='g' id='s6'>Save</button></div>\n" +
        "<div id='sup' hidden class='c'>Support WhatsApp number<input id='supn' type='tel' placeholder='10 digit number'><button class='g' id='s8'>Save</button></div>\n" +
        "<div id='soc' hidden class='c'><input id='ig' placeholder='Instagram link'><input id='yt' placeholder='YouTube link'><button class='g' id='s9'>Save</button><button class='x' id='dig'>🗑️ Delete Instagram</button><button class='x' id='dyt'>🗑️ Delete YouTube</button></div>\n" +
        "<div id='menu' hidden><div class='c' style='display:flex;flex-direction:row-reverse;justify-content:space-between;align-items:center'><button class='sw' id='old' aria-label='Hide sample menu'></button>Hide old sample menu</div>\n" +
        "<div class='c'><input id='n' placeholder='Item name'><input id='pr' type='number' placeholder='Price AED (bina kg/gram)'><div class='two'><input id='f' type='number' placeholder='1kg AED '><input id='h' type='number' placeholder='500g AED  (optional)'></div><input id='q' type='number' placeholder='250g AED  (optional)'><input id='cat' list='cats' placeholder='Choose or type a category'><datalist id='cats'></datalist><input id='d' placeholder='Short description (optional)'><input id='p' type='file' accept='image/*'><button class='g' id='s7'>➕ Save Menu</button></div>\n" +
        "<button id='view' style='margin-top:60px'>📋 View Menu</button><div id='box' hidden><div class='two'><button id='ta'></button><button id='td'></button></div><div id='list'></div></div></div>\n" +
        "<script>\n" +
        "var $=function(i){return document.getElementById(i)},cfg={gst:5,deliveryFee:0,promoOn:false,promoCode:'',banners:['','','',''],riders:[],menu:[]},sha=null,page='home',img='',off=false,editing='';\n" +
        "var PAGES=['tmr','home','feat','gstv','promo','ban','rid','upiv','rep','sup','soc','menu'],NAMES={tmr:'⌚ Order Auto Delete',home:'⚙️ Manage App',feat:'🧩 App Features',menu:'🛒 Add Item',gstv:'🧾 VAT & Delivery',promo:'🎟️ Promo Codes',ban:'🖼️ Banners',rid:'🛵 Riders',upiv:'📲 UPI ID',rep:'📊 Report',sup:'🎧 Support Team',soc:'📱 Social Media'};\n" +
        "$('au').value='dairah';$('ap').value=AndroidMenu.getKey()||localStorage.getItem('tok')||'';\n" +
        "function msg(t){$('m').textContent=t;$('m').style.color=/^(✅|📷|Saving|Loading|Uploading)/.test(t)?'#1d4ed8':'#b91c1c'}\n" +
        "function go(p){page=p;if(p==='upiv'){$('lock').hidden=false;$('upiform').hidden=true;$('pw').value='';$('lockTxt').textContent=cfg.pin?'Enter owner password':'Create a new owner password'}PAGES.forEach(function(x){$(x).hidden=x!==p});$('title').textContent=NAMES[p];msg('');scrollTo(0,0)}\n" +
        "$('back').onclick=function(){if(page==='home'||!$('login').hidden)AndroidMenu.close();else go(page==='feat'||page==='menu'?'home':'feat')};\n" +
        "document.querySelectorAll('[data-go]').forEach(function(b){b.onclick=function(){go(b.getAttribute('data-go'))}});\n" +
        "function repoName(){var v=$('au').value.trim();return v.indexOf('/')<0?'Sameerkh0/'+v:v}\n" +
        "function api(path,body){return fetch('/api/gh?path='+encodeURIComponent(path),{method:body?'PUT':'GET',cache:'no-store',headers:{'X-Key':$('ap').value.trim()},body:body?JSON.stringify(body):undefined})}\n" +
        "function fail(r){var bad=r.status===401||((r.status===403||r.status===404)&&!localStorage.getItem('cache'));if(r.status===401){AndroidMenu.setKey('');localStorage.removeItem('tok')}if(bad)$('login').hidden=false;throw new Error(bad?'Wrong username or password.':'Error '+r.status+'. Try again.')}\n" +
        "function upload(name,data){return api(name).then(function(r){if(r.status===404)return{};if(!r.ok)fail(r);return r.json()}).then(function(j){return api(name,{message:'photo',content:data,sha:j.sha})}).then(function(r){if(!r.ok)fail(r)})}\n" +
        "function local(){if(window.AndroidMenu&&AndroidMenu.local)AndroidMenu.local((cfg.riders||[]).join(','),cfg.owner||'')}\n" +
        "function show(){$('gst').value=cfg.gst;var dl=cfg.delivery||{};$('bkm').value=dl.baseKm||'';$('bfare').value=dl.baseFare||'';$('pkm').value=dl.perKm||'';$('ll').value=dl.latlng||'';$('code').value=cfg.promoCode;$('sw').className=cfg.promoOn?'sw on':'sw';$('old').className=cfg.hideOld?'sw on':'sw';$('upi').value=cfg.payLink||'';$('own').value=cfg.owner||'';$('supn').value=cfg.support||'';$('ig').value=cfg.instagram||'';$('yt').value=cfg.youtube||'';$('open').className=cfg.open===false?'sw':'sw on';$('openTxt').textContent=cfg.open===false?'OFF':'ON';\n" +
        " for(var i=0;i<6;i++)$('r'+i).value=cfg.riders[i]||'';for(i=0;i<4;i++)$('a'+i).value=cfg.banners[i]||'';for(i=0;i<4;i++){var g=(cfg.bannerImgs||[])[i];$('bs'+i).textContent=g==='off'?'❌ Banner deleted':g?'✅ Banner laga hai: '+(cfg.banners[i]||'(naam nahi likha)'):'Default banner'+(cfg.banners[i]?': '+cfg.banners[i]:'')}draw()}\n" +
        "function keep(){localStorage.setItem('cache',JSON.stringify({cfg:cfg,sha:sha}))}\n" +
        "function load(quiet){if(!$('au').value.trim()||!$('ap').value.trim()){msg('Enter the app password.');return}if(quiet!==true)msg('Loading...');\n" +
        " return api('settings.json').then(function(r){if(r.status===404){return api('index.html').then(function(x){if(!x.ok)fail(x);sha=null})}if(!r.ok)fail(r);return r.json().then(function(j){sha=j.sha;cfg=Object.assign(cfg,JSON.parse(decodeURIComponent(escape(atob(j.content.split(String.fromCharCode(10)).join(''))))))})}).then(function(){localStorage.setItem('repo',$('au').value.trim());localStorage.setItem('tok',$('ap').value.trim());AndroidMenu.setKey($('ap').value.trim());$('login').hidden=true;keep();show();local();if(quiet!==true)go('home')}).catch(function(e){if(AndroidMenu.getKey()){$('login').hidden=true;if(quiet!==true)go('home')}else if(quiet!==true||!$('login').hidden)$('login').hidden=false;msg(e.message==='Failed to fetch'?'Internet band hai, purana data dikh raha hai.':e.message)})}\n" +
        "$('go').onclick=function(){var fresh=!localStorage.getItem('cache');Promise.resolve(load()).then(function(){if(fresh&&localStorage.getItem('cache')&&(cfg.upi||cfg.support||cfg.owner||(cfg.riders||[]).length)&&confirm('Naya setup? OK dabane par purana UPI, Support, Report aur Rider number sabke liye DELETE ho jayega. Cancel = rehne do.'))save({upi:'',upiName:'',pin:'',support:'',owner:'',riders:[]})})};\n" +
        "$('s8').onclick=function(){var v=num($('supn').value);if(v.length<10){msg('Enter a valid number.');return}save({support:v})};\n" +
        "$('s9').onclick=function(){var i=$('ig').value.trim(),y=$('yt').value.trim();if((i&&!/^https:\\/\\/(www\\.)?instagram\\.com\\//.test(i))||(y&&!/^https:\\/\\/((www\\.|m\\.)?youtube\\.com|youtu\\.be)\\//.test(y))){msg('Paste the full https link.');return}save({instagram:i,youtube:y})};\n" +
        "[['dig','instagram'],['dyt','youtube']].forEach(function(p){$(p[0]).onclick=function(){if(!sure(this))return;var change={};change[p[1]]='';last=null;save(change)}});\n" +
        "function save(change){msg('Saving...');var next;return api('settings.json').then(function(r){if(r.status===404)return null;if(!r.ok)fail(r);return r.json()}).then(function(j){var base=cfg;if(j){sha=j.sha;base=Object.assign({},cfg,JSON.parse(decodeURIComponent(escape(atob(j.content.split(String.fromCharCode(10)).join(''))))))}next=Object.assign({},base,change);return api('settings.json',{message:'settings update',sha:sha||undefined,content:btoa(unescape(encodeURIComponent(JSON.stringify(next))))})}).then(function(r){if(!r.ok)fail(r);return r.json()}).then(function(j){sha=j.content.sha;cfg=next;done(last);last=null;keep();show();local();msg('✅ Saved');return true}).catch(function(e){msg(e.message);show();return false})}\n" +
        "function num(v){var d=v.replace(/[^0-9]/g,'');return d.length===10?'91'+d:d}\n" +
        "function okCode(c){var n=Number((c.match(/[0-9]+$/)||[0])[0]);return n>0&&n<100}\n" +
        "$('s1').onclick=function(){var g=Number($('gst').value),k=$('bkm').value,f=$('bfare').value,p=$('pkm').value,l=$('ll').value.trim();if(!(g>=0&&g<=50&&Number(k)>0&&f!==''&&Number(f)>=0&&Number(p)>=0)){msg('Enter VAT, base km, base AED and per km.');return}if(!/^-?[0-9]+[.][0-9]+ *, *-?[0-9]+[.][0-9]+$/.test(l)){msg('Enter shop lat, lng.');return}save({gst:g,delivery:{latlng:l,baseKm:Number(k),baseFare:Number(f),perKm:Number(p)}})};\n" +
        "$('s2').onclick=function(){var c=$('code').value.trim().toUpperCase();if(!okCode(c)){msg('Code must end with the discount, like SAVE10.');return}save({promoCode:c})};\n" +
        "$('sw').onclick=function(){var c=$('code').value.trim().toUpperCase();if(!cfg.promoOn&&!okCode(c)){msg('Enter a code first, like SAVE10.');return}save({promoOn:!cfg.promoOn,promoCode:c})};\n" +
        "function shrink(file,w,done,bad){var u=new Image();u.onerror=bad||function(){msg('This photo cannot be opened.')};u.onload=function(){var k=Math.min(1,w/u.width),c=document.createElement('canvas');c.width=u.width*k;c.height=u.height*k;c.getContext('2d').drawImage(u,0,0,c.width,c.height);done(c.toDataURL('image/jpeg',0.75).split(',')[1])};u.src=URL.createObjectURL(file)}\n" +
        "function sure(b){if(b.dataset.ask){clearTimeout(b.dataset.ask);delete b.dataset.ask;b.textContent=b.dataset.label;return true}b.dataset.label=b.textContent;b.textContent='Tap again to delete';b.dataset.ask=setTimeout(function(){delete b.dataset.ask;b.textContent=b.dataset.label},4000);return false}\n" +
        "[0,1,2,3].forEach(function(i){var c=document.createElement('div');c.className='c';c.innerHTML='<b>Banner '+(i+1)+'</b><div id=\"bs'+i+'\"></div><input type=\"file\" accept=\"image/*\"><input id=\"a'+i+'\" placeholder=\"Item name, WhatsApp no. or COPY\"><button class=\"g\">Save Banner '+(i+1)+'</button><button class=\"x\">🗑️ Delete Banner '+(i+1)+'</button><div></div>';\n" +
        " var file=c.querySelector('[type=file]'),btn=c.querySelector('button'),st=c.lastChild;\n" +
        " function say(t,bad){st.textContent=t;st.style.cssText='font-weight:700;text-align:center;color:'+(bad?'#b91c1c':'#1d4ed8')}\n" +
        " btn.onclick=function(){var f=file.files[0],acts=(cfg.banners||['','','','']).slice(),imgs=(cfg.bannerImgs||['','','','']).slice();acts[i]=$('a'+i).value.trim();btn.disabled=true;say(f?'Uploading...':'Saving...');\n" +
        "  var up=f?new Promise(function(ok,no){shrink(f,1000,ok,function(){no(new Error('This photo cannot be opened.'))})}).then(function(d){var name='banner'+(i+1)+'_'+Date.now()+'.jpg';return upload(name,d).then(function(){imgs[i]=name})}):Promise.resolve();\n" +
        "  up.then(function(){return save({banners:acts,bannerImgs:imgs})}).then(function(ok){if(ok){file.value='';say('✅ Banner saved')}else say($('m').textContent,true)}).catch(function(e){say(e.message,true)}).then(function(){btn.disabled=false})};\n" +
        " var del=c.querySelector('.x');del.onclick=function(){if(!sure(del))return;var acts=(cfg.banners||['','','','']).slice(),imgs=(cfg.bannerImgs||['','','','']).slice();acts[i]='';imgs[i]='off';del.disabled=true;say('Saving...');last=null;\n" +
        "  save({banners:acts,bannerImgs:imgs}).then(function(ok){if(ok){file.value='';say('✅ Banner deleted')}else say($('m').textContent,true);del.disabled=false})};\n" +
        " $('ban').appendChild(c)});\n" +
        "for(var k=0;k<6;k++){var r=document.createElement('input');r.type='tel';r.id='r'+k;r.placeholder='Rider '+(k+1);$('riders').appendChild(r)}\n" +
        "$('s4').onclick=function(){var a=[];for(var i=0;i<6;i++){var v=num($('r'+i).value);if(v)a.push(v)}save({riders:a})};\n" +
        "function hash(t){return crypto.subtle.digest('SHA-256',new TextEncoder().encode('sos:'+t)).then(function(b){return Array.from(new Uint8Array(b)).map(function(x){return x.toString(16).padStart(2,'0')}).join('')})}\n" +
        "function opened(){$('lock').hidden=true;$('upiform').hidden=false;$('pw').value='';msg('')}\n" +
        "$('unlock').onclick=function(){var p=$('pw').value;if(p.length<4){msg('Password must have 4 or more characters.');return}hash(p).then(function(x){if(!cfg.pin){save({pin:x}).then(function(ok){if(ok)opened()})}else if(cfg.pin===x)opened();else msg('Wrong password.')})};\n" +
        "$('s5').onclick=function(){var u=$('upi').value.trim();if(u&&u.indexOf('https://')!==0){msg('Link must start with https://');return}save({payLink:u})};\n" +
        "$('s7p').onclick=function(){var p=$('npw').value;if(p.length<4){msg('Password must have 4 or more characters.');return}hash(p).then(function(x){save({pin:x}).then(function(ok){if(ok){$('npw').value='';msg('✅ Password changed.')}})})};\n" +
        "$('open').onclick=function(){save({open:cfg.open===false})};\n" +
        "$('s6').onclick=function(){var v=num($('own').value);if(v.length<10){msg('Enter a valid number.');return}save({owner:v})};\n" +
        "$('old').onclick=function(){save({hideOld:!cfg.hideOld})};\n" +
        "function add(box,text,fn){var b=document.createElement('button');b.textContent=text;b.onclick=fn;box.appendChild(b)}\n" +
        "function draw(){var list=cfg.menu,n=list.filter(function(m){return m.off}).length,seen={};$('ta').textContent='✅ Active ('+(list.length-n)+')';$('td').textContent='⏸️ Deactivated ('+n+')';$('ta').className=off?'':'g';$('td').className=off?'g':'';$('list').textContent='';$('cats').textContent='';\n" +
        " ['Grocery','Beauty Products','Vegetables','Drinks'].concat(list.map(function(m){return m.cat})).forEach(function(c){if(c&&!seen[c]){seen[c]=1;var o=document.createElement('option');o.value=c;$('cats').appendChild(o)}});\n" +
        " list.forEach(function(m,i){if(!!m.off!==off)return;var c=document.createElement('div');c.className='c';c.textContent=m.name+(m.unit==='price'?' | AED ':' | 1kg AED ')+m.full+(m.half?' | 500g AED '+m.half:'')+(m.quarter?' | 250g AED '+m.quarter:'')+' | '+m.cat;\n" +
                "  add(c,'✏️ Edit',function(){editing=m.name;$('n').value=m.name;$('pr').value=m.unit==='price'?m.full:'';$('f').value=m.unit==='price'?'':m.full;$('h').value=m.half||'';$('q').value=m.quarter||'';$('cat').value=m.cat;$('d').value=m.desc||'';scrollTo(0,0)});\n" +
        "  add(c,m.off?'▶️ Activate':'⏸️ Deactivate',function(){var x=list.slice();x[i]=Object.assign({},m,{off:!m.off});save({menu:x})});\n" +
        "  add(c,'🗑️ Delete',function(){if(this.textContent.indexOf('again')<0){this.textContent='Tap again to delete';return}var x=list.slice();x.splice(i,1);save({menu:x})});$('list').appendChild(c)})}\n" +
        "$('view').onclick=function(){$('box').hidden=!$('box').hidden};$('ta').onclick=function(){off=false;draw()};$('td').onclick=function(){off=true;draw()};\n" +
        "$('p').onchange=function(){img='';if(this.files[0])shrink(this.files[0],600,function(d){img=d;msg('📷 Photo ready')})};\n" +
        "$('s7').onclick=function(){var n=$('n').value.trim(),pr=Number($('pr').value)||0,f=pr>0?pr:Number($('f').value),btn=this;if(!n||!(f>0)){msg('Enter item name and price.');return}\n" +
        " var x=cfg.menu.slice(),key=(editing||n).toLowerCase(),i=-1;x.forEach(function(m,k){if(m.name.toLowerCase()===key)i=k});\n" +
        " var item={name:n,full:f,half:pr>0?0:Number($('h').value)||0,quarter:pr>0?0:Number($('q').value)||0,unit:pr>0?'price':'',cat:$('cat').value.trim()||'Grocery',desc:$('d').value.trim(),img:i>=0?x[i].img:'',off:i>=0?!!x[i].off:false};\n" +
         " btn.disabled=true;msg('Saving...');var name='item_'+Date.now()+'.jpg';(img?upload(name,img).then(function(){item.img=name}):Promise.resolve()).then(function(){if(i>=0)x[i]=item;else x.unshift(item);return save({menu:x})}).then(function(ok){if(ok){img='';editing='';['n','pr','f','h','q','cat','d','p'].forEach(function(k){$(k).value=''})}}).catch(function(e){msg(e.message)}).then(function(){btn.disabled=false})};\n" +
        "var cached=null;try{cached=JSON.parse(localStorage.getItem('cache'))}catch(e){}\n" +
        "var last=null;\n" +
     "function undo(b){if(b.classList.contains('done')){b.classList.remove('done');b.textContent=b.dataset.t}}\n" +
        "function done(b){if(!b||!b.classList.contains('g')||b.id==='go'||b.id==='unlock')return;if(!b.dataset.t)b.dataset.t=b.textContent;b.classList.add('done');b.textContent='✅ Saved'}\n" +
        "document.addEventListener('click',function(e){if(e.target.classList.contains('g')){undo(e.target);last=e.target}},true);\n" +
        "['input','change'].forEach(function(n){document.addEventListener(n,function(e){var c=e.target.closest&&e.target.closest('.c,#menu>.c');if(c)c.querySelectorAll('.g').forEach(undo)},true)});\n" +
        "show();if($('au').value&&$('ap').value){$('login').hidden=true;if(cached){cfg=cached.cfg;sha=cached.sha;show();go('home');load(true)}else load()}else $('login').hidden=false;\n" +
        "</script>\n" +
        "<script>\n(function(){var d=function(i){return document.getElementById(i)};\nfunction call(o){o=o||{};o.headers={'X-Key':d('ap').value.trim()};o.cache='no-store';return fetch('/api/timer',o).then(function(r){if(!r.ok)throw new Error(r.status===401?'Pehle Login karein':'Error '+r.status);return r.json()})}\nfunction show(j){var h=Math.floor(j.mins/60),m=j.mins%60;d('tt').value=j.time;if(j.mode==='after'){d('th').value=h;d('tm').value=m}\nd('tmsg').textContent=j.mode==='fix'?'✅ Roz '+j.time+' baje sab orders delete honge':j.mode==='after'?'✅ Har order '+h+' ghante '+m+' minute baad delete hoga':'Auto delete band hai'}\nfunction err(e){d('tmsg').textContent=e.message}\nfunction save(b){b.tz=-new Date().getTimezoneOffset();d('tmsg').textContent='Saving...';call({method:'POST',body:JSON.stringify(b)}).then(show).catch(err)}\nd('tmrb').addEventListener('click',function(){call().then(show).catch(err)});\nd('tfix').onclick=function(){if(!d('tt').value){err(new Error('Time chuno'));return}save({mode:'fix',time:d('tt').value})};\nd('taft').onclick=function(){var n=Math.round((Number(d('th').value)||0)*60+(Number(d('tm').value)||0));if(n<1||n>1440){err(new Error('1 minute se 24 ghante tak likhein'));return}save({mode:'after',mins:n})};\nd('toff').onclick=function(){save({mode:'off'})}})();\n</script>\n";

    // Telegram ka dark background / wallpaper pehle pal se hi off-white
    private static final String LIGHT_BG_JS =
        "(function(){if(!document.documentElement||document.getElementById('bharat-bg'))return;" +
        "var s=document.createElement('style');s.id='bharat-bg';" +
        "s.textContent='html,body,#page-chats,#main-columns,.chats-container,#column-center,.chat,.bubbles{background:#f6f4ef !important;background-image:none !important}" +
        ".chat-background,.bubble-tail{display:none !important}';" +
        "document.documentElement.appendChild(s)})()";

    private void paintLight(final WebView view, final int left) {
        view.evaluateJavascript(LIGHT_BG_JS, null);
        if (left > 0) view.postDelayed(new Runnable() { @Override public void run() { paintLight(view, left - 1); } }, 100);
    }

    private Dialog manageDialog;
    private android.widget.TextView cover;
    private final Runnable hideCoverTask = new Runnable() { @Override public void run() { if (cover != null) cover.setVisibility(android.view.View.GONE); } };

    private void showCover() {
        if (cover == null) return;
        cover.setVisibility(android.view.View.VISIBLE);
        cover.removeCallbacks(hideCoverTask);
        cover.postDelayed(hideCoverTask, 12000);
    }
    private ValueCallback<Uri[]> fileCallback;
    private boolean panelChanged;

    // PC / Chromebook / tablet = true, phone = false
    private boolean isBigScreen() {
        android.content.pm.PackageManager pm = getPackageManager();
        return pm.hasSystemFeature("android.hardware.type.pc")
            || pm.hasSystemFeature("org.chromium.arc.device_management")
            || getResources().getConfiguration().smallestScreenWidthDp >= 600;
    }

    private String ownerPhone() {
        String o = getSharedPreferences("manage", Context.MODE_PRIVATE).getString("owner", "").replaceAll("[^0-9]", "");
        return o.isEmpty() ? OWNER_PHONE : o;
    }

    private String ridersJs() {
        String csv = getSharedPreferences("manage", Context.MODE_PRIVATE).getString("riders", "").replaceAll("[^0-9,]", "");
        if (csv.isEmpty()) return RIDERS_JS;
        String[] n = csv.split(",");
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < n.length; i++) b.append(i > 0 ? "," : "").append("{name:'Rider ").append(i + 1).append("',phone:'").append(n[i]).append("'}");
        return b.append("]").toString();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 77 && fileCallback != null) {
            fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
            fileCallback = null;
        }
    }

    private void showManage() {
        manageDialog = new Dialog(this, android.R.style.Theme_Light_NoTitleBar);
        WebView m = new WebView(this);
        m.getSettings().setJavaScriptEnabled(true);
        m.getSettings().setDomStorageEnabled(true);
        m.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public String getKey() {
                return getSharedPreferences("sos", MODE_PRIVATE).getString("key", "");
            }
            @JavascriptInterface
            public void setKey(String k) {
                getSharedPreferences("sos", MODE_PRIVATE).edit().putString("key", k).commit();
            }
            @JavascriptInterface
            public void close() {
                runOnUiThread(new Runnable() { @Override public void run() {
                    manageDialog.dismiss();
                    if (panelChanged) { panelChanged = false; webView.reload(); }
                } });
            }

            @JavascriptInterface
            public void local(String riders, String owner) {
                android.content.SharedPreferences p = getSharedPreferences("manage", Context.MODE_PRIVATE);
                if (!riders.equals(p.getString("riders", "")) || !owner.equals(p.getString("owner", ""))) panelChanged = true;
                p.edit().putString("riders", riders).putString("owner", owner).apply();
            }
        }, "AndroidMenu");
        m.setWebChromeClient(new WebChromeClient() {
          @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                try { startActivityForResult(params.createIntent(), 77); }
                catch (Exception e) { fileCallback = null; return false; }
                return true;
            }
        });
        m.loadDataWithBaseURL("https://sajilo-mart-apk.sameerkhan7980ssss.workers.dev/", MANAGE_HTML, "text/html", "utf-8", null);
        manageDialog.setContentView(m);
        manageDialog.show();
    }

    public class TastroPrintBridge {
        @JavascriptInterface
        public void hideCover() {
            runOnUiThread(hideCoverTask);
        }

        @JavascriptInterface
        public void openManage() {
            runOnUiThread(new Runnable() { @Override public void run() { showManage(); } });
        }

        @JavascriptInterface
        public void printBill(final String rawText, final String htmlReceipt) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String b64 = Base64.encodeToString(rawText.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                        Intent rawbt = new Intent(Intent.ACTION_VIEW, Uri.parse("rawbt:base64," + b64));
                        startActivity(rawbt);
                    } catch (Exception e) {
                        printWebView = new WebView(MainActivity.this);
                        printWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                if (url.startsWith("http")) showCover();
            }

       @Override
                            public void onPageFinished(WebView view, String url) {
                                PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                                PrintDocumentAdapter adapter = printWebView.createPrintDocumentAdapter("Bharat_POS_Bill");
                                pm.print("Bharat_POS_Order_Receipt", adapter, new PrintAttributes.Builder().build());
                            }
                        });
                        printWebView.loadDataWithBaseURL(null, htmlReceipt, "text/HTML", "UTF-8", null);
                    }
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);
        cover = new android.widget.TextView(this);
        cover.setTextSize(18);
        cover.setTextColor(0xFF14532D);
        cover.setBackgroundColor(0xFFF6F4EF);
        cover.setGravity(android.view.Gravity.CENTER);
        cover.setClickable(true);
        cover.setText(RESTAURANT_NAME + "\n\nLoading...");
        new java.io.File(getFilesDir(), "panel.png").delete();
        addContentView(cover, new android.view.ViewGroup.LayoutParams(-1, -1));
        cover.setVisibility(android.view.View.GONE);
        webView.setBackgroundColor(0xFFF6F4EF);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUserAgentString(isBigScreen()
            ? "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            : "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");

        webView.addJavascriptInterface(new TastroPrintBridge(), "TastroPrinter");
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                if (url.startsWith("http")) paintLight(view, 100);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest req, android.webkit.WebResourceError err) {
                if (!req.isForMainFrame()) return;
                runOnUiThread(hideCoverTask);
                String url = req.getUrl().toString().replace("'", "%27");
                String html = "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                    + "<body style='margin:0;height:100vh;display:flex;flex-direction:column;align-items:center;justify-content:center;background:#f6f4ef;color:#1c1917;font-family:sans-serif'>"
                    + "<div style='font-size:60px'>📶</div><h2>No Internet Connection</h2><p>Please check your network.</p>"
                    + "<a href='" + url + "' style='background:#15803d;color:#fff;padding:13px 34px;border-radius:12px;text-decoration:none;font-weight:700'>Try Again</a>"
                    + "<script>window.ononline=function(){location.replace('" + url + "')}</script></body>";
                view.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
            }

         @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("whatsapp://") || url.startsWith("https://" + "wa.me/")) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
                    catch (Exception e) {
                        if (url.startsWith("whatsapp://send?")) {
                            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.replace("whatsapp://send?", "https://" + "api.whatsapp.com/send?")))); } catch (Exception ignored) {}
                        }
                    }
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                String js =
                    "(function() {" +
                              "  var RES_FULL = '" + RESTAURANT_NAME + "';" +
                    "  var RES_ADDR = '" + RESTAURANT_ADDRESS + "';" +
                    "  var RES_TRN = '" + RESTAURANT_TRN + "';" +
                    "  var OWNER_PHONE = '" + ownerPhone() + "';" +
                    "  var RIDERS = " + ridersJs() + ";" +
                    "  if (!document.getElementById('tastro-pos-style')) {" +
                    "    var st = document.createElement('style');" +
                    "    st.id = 'tastro-pos-style';" +
                    "    st.innerHTML = '" +
                    "      .sidebar-header.topbar, .chat-input, #column-left, .pinned-container, .bubble-avatar, .avatar-like, .service-msg, .is-service, .bubble.service { display: none !important; }" +
                    "      .chat-background, .chat-background-item, .bubbles, #column-center { background: #f6f4ef !important; background-image: none !important; }" +
                    "      #column-center { width: 100% !important; max-width: 100% !important; height: 100vh !important; }" +
                    "      .bubbles { top: var(--tastro-top, 202px) !important; height: calc(100vh - var(--tastro-top, 202px)) !important; box-sizing: border-box !important; }" +
                    "      .bubbles-inner { padding-top: 14px !important; padding-bottom: 50px !important; }" +
                    "      .bubbles-group { padding-left: 8px !important; padding-right: 8px !important; width: 100% !important; max-width: 100% !important; }" +
                    "      .bubble-content { background: #ffffff !important; border: 1px solid #d6d3d1 !important; border-radius: 14px !important; box-shadow: 0 3px 10px rgba(0,0,0,0.06) !important; }" +
                    "      .bubble .message { color: #1c1917 !important; }" +
                    "      .bubble .message a { color: #15803d !important; font-weight: 700 !important; }" +
                    "      .reply-markup-button { background: #f0fdf4 !important; border: 1px solid #15803d !important; color: #14532d !important; border-radius: 8px !important; font-weight: 700 !important; }" +
                    "      .reply-markup-button.tastro-step-done { background: #15803d !important; border-color: #14532d !important; color: #ffffff !important; }" +
                    "      #tastro-pos-wrap { position: fixed; top: 0; left: 0; right: 0; z-index: 99999; background: #f6f4ef; padding: 8px; box-sizing: border-box; box-shadow: 0 3px 12px rgba(0,0,0,0.08); font-family: sans-serif; border-bottom: 1px solid #e7e5e4; }" +
                    "      .t-row1 { display: flex; gap: 6px; margin-bottom: 7px; }" +
                    "      .t-box { flex: 1; height: 52px; border-radius: 10px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #fff; font-weight: 800; }" +
                    "      .t-rdy { background: linear-gradient(135deg, #ea580c, #c2410c); }" +
                    "      .t-way { background: linear-gradient(135deg, #2563eb, #1d4ed8); }" +
                    "      .t-del { background: linear-gradient(135deg, #16a34a, #15803d); }" +
                    "      .t-tot { background: linear-gradient(135deg, #0d9488, #0f766e); }" +
                    "      .t-can { background: linear-gradient(135deg, #dc2626, #b91c1c); }" +
                    "      .t-lbl { font-size: 9px; letter-spacing: 0.4px; text-transform: uppercase; }" +
                    "      .t-num { font-size: 18px; line-height: 1.1; margin-top: 2px; }" +
                    "      .t-row2 { display: flex; gap: 6px; margin-bottom: 7px; }" +
                    "      .t-eq-box { flex: 1; height: 32px; background: #ffffff; border: 1.5px solid #14532d; border-radius: 999px; display: flex; align-items: center; justify-content: center; gap: 5px; font-size: 11px; font-weight: 800; color: #14532d; cursor: pointer; white-space: nowrap; }" +
                    "      .t-dot { width: 8px; height: 8px; background: #16a34a; border-radius: 50%; }" +
                    "      .t-row3 { display: flex; gap: 5px; }" +
                    "      .t-pill { flex: 1; padding: 6px 2px; border-radius: 999px; font-size: 10px; font-weight: 700; text-align: center; cursor: pointer; background: #ffffff; border: 1px solid #14532d; color: #14532d; user-select: none; white-space: nowrap; }" +
                    "      .p-snd.off, .p-prt.off { border-color: #a8a29e; color: #78716c; background: #f5f5f4; }" +
                    "      .tastro-rider-row { display: flex; gap: 5px; margin-top: 6px; }" +
                    "      .tastro-rider-btn { flex: 1; background: #ffffff; color: #14532d; border: 1px solid #14532d; border-radius: 8px; padding: 7px 4px; font-size: 11px; font-weight: 700; text-align: center; cursor: pointer; }" +
                    "      .tastro-rider-btn.sent { background: #15803d; color: #fff; }" +
                    "      .tastro-print-btn { width: 100%; margin-top: 6px; background: #14532d; color: #ffffff; border-radius: 8px; padding: 9px 6px; font-size: 12px; font-weight: 800; text-align: center; cursor: pointer; }" +
                    "      .tastro-cancelled-card .bubble-content { background: #fef2f2 !important; border: 1px solid #dc2626 !important; }" +
                    "      @media (min-width: 700px) {" +
                    "        #column-center { position: fixed !important; left: 0 !important; right: 0 !important; top: 0 !important; margin: 0 !important; transform: none !important; }" +
                    "        .bubbles-inner { max-width: 760px !important; margin-left: auto !important; margin-right: auto !important; }" +
                    "        .t-lbl { font-size: 11px; } .t-num { font-size: 22px; } .t-eq-box { font-size: 13px; } .t-pill { font-size: 12px; }" +
                    "      }" +
                    "      @media (min-width: 900px) {" +
                    "        #tastro-pos-wrap { display: grid; grid-template-columns: 3fr 2fr; gap: 8px; padding: 8px max(8px, calc((100% - 1200px) / 2)); }" +
                    "        #tastro-pos-wrap > div { margin: 0; align-items: center; }" +
                    "      }" +
                    "    ';" +
                    "    document.head.appendChild(st);" +
                    "  }" +
                                       "  if (!document.getElementById('tastro-pos-wrap')) {" +
                    "    var wrap = document.createElement('div');" +
                    "    wrap.id = 'tastro-pos-wrap';" +
                    "    wrap.innerHTML = '" +
                    "      <div class=\"t-row1\">" +
                    "        <div class=\"t-box t-rdy\"><span class=\"t-lbl\">📦 Ready Order</span><span class=\"t-num\" id=\"t-rdy-cnt\">00</span></div>" +
                    "        <div class=\"t-box t-way\"><span class=\"t-lbl\">🛵 On The Way</span><span class=\"t-num\" id=\"t-way-cnt\">00</span></div>" +
                    "        <div class=\"t-box t-del\"><span class=\"t-lbl\">✅ Delivered</span><span class=\"t-num\" id=\"t-del-cnt\">00</span></div>" +
                    "      </div>" +
                    "      <div class=\"t-row1\">" +
                    "        <div class=\"t-box t-tot\"><span class=\"t-lbl\">📦 Total Orders</span><span class=\"t-num\" id=\"t-tot-cnt\">00</span></div>" +
                    "        <div class=\"t-box t-can\"><span class=\"t-lbl\">❌ Cancelled</span><span class=\"t-num\" id=\"t-can-cnt\">00</span></div>" +
                    "      </div>" +
                    "      <div class=\"t-row2\">" +
                    "        <div class=\"t-eq-box\"><span class=\"t-dot\"></span><span>LIVE POS</span></div>" +
                    "        <div class=\"t-eq-box\" id=\"t-rider-modal-btn\"><span>🛵 RIDERS</span></div>" +
                    "        <div class=\"t-eq-box\" id=\"t-sales-box\"><span>💰 SALES: 0</span></div>" +
                    "        <div class=\"t-eq-box\" id=\"t-manage-btn\"><span>⚙️ MANAGE APP</span></div>" +
                    "      </div>" +
                    "      <div class=\"t-row3\">" +
                    "        <div class=\"t-pill p-snd\" id=\"t-snd-btn\">🔔 Sound: ON</div>" +
                    "        <div class=\"t-pill p-prt\" id=\"t-prt-btn\">🖨️ Auto-Print: ON</div>" +
                    "        <div class=\"t-pill p-rep\" id=\"t-rep-btn\">📊 Report</div>" +
                    "        <div class=\"t-pill p-rst\" id=\"t-rst-btn\">🔄 Reset</div>" +
                    "      </div>" +
                    "    ';" +
                                                                            "    document.body.appendChild(wrap);" +
                    "    document.getElementById('t-manage-btn').onclick = function(){ window.TastroPrinter.openManage(); };" +
                    "    var rMod = document.createElement('div');" +
                    "    rMod.id = 'tastro-rider-modal';" +
                    "    rMod.style.cssText = 'display:none;position:fixed;inset:0;background:rgba(28,25,23,0.6);z-index:999999;align-items:center;justify-content:center;padding:12px;font-family:sans-serif;';" +
                    "    rMod.onclick = function(e) { if (e.target === rMod) rMod.style.display = 'none'; };" +
                    "    rMod.innerHTML = '" +
                    "      <div style=\"background:#f6f4ef;width:100%;max-width:420px;max-height:88vh;display:flex;flex-direction:column;border-radius:18px;border:2px solid #14532d;overflow:hidden;\">" +
                    "        <div style=\"background:#14532d;color:#fff;padding:12px 14px;display:flex;justify-content:space-between;align-items:center;\">" +
                    "          <button type=\"button\" id=\"t-rider-back-btn\" style=\"display:none;background:rgba(255,255,255,0.2);border:none;color:#fff;padding:5px 10px;border-radius:8px;font-weight:800;\">← Back</button>" +
                    "          <strong id=\"t-rider-head-title\" style=\"font-size:15px;\">🛵 Rider Cash & Order Hisab</strong>" +
                    "          <button type=\"button\" id=\"t-rider-close\" style=\"border:none;background:rgba(255,255,255,0.2);color:#fff;width:28px;height:28px;border-radius:50%;font-weight:800;\">✕</button>" +
                    "        </div>" +
                    "        <div id=\"t-rider-top-totals\" style=\"background:#ecfdf5;border-bottom:1px solid #bbf7d0;padding:10px 14px;display:flex;justify-content:space-around;font-size:12px;font-weight:800;color:#14532d;\"></div>" +
                    "        <div id=\"t-rider-log-body\" style=\"padding:12px;overflow-y:auto;display:flex;flex-direction:column;gap:10px;\"></div>" +
                    "      </div>" +
                    "    ';" +
                                       "    document.body.appendChild(rMod);" +
                    "    document.getElementById('t-rider-modal-btn').onclick = function() { window.tastroOpenRiderLog(); };" +
                    "    document.getElementById('t-rider-close').onclick = function() { rMod.style.display = 'none'; };" +
                    "    document.getElementById('t-rider-back-btn').onclick = function() { window.tastroOpenRiderLog(); };" +
                    "    window.tastroBuildAndPrint = function(slipText) {" +
                    "      var lines = slipText.split('\\n').map(function(l){ return l.trim(); }).filter(Boolean);" +
                    "      var ordM = slipText.match(/#(\\d+)/); var ordId = ordM ? ordM[1] : '0000';" +
                    "      var cName = 'Walk-in', cPhone = '-', cArea = '', cBldg = '', cRoom = '', cNote = '-', sub = '0', vat = '0', delChg = 'FREE', gTot = '0', payMode = 'CASH ON DELIVERY', items = [];" +
                    "      lines.forEach(function(l) {" +
                    "        if (l.indexOf('Customer Name:') === 0) cName = l.replace('Customer Name:', '').trim();" +
                    "        else if (l.indexOf('Customer Phone:') === 0) cPhone = l.replace('Customer Phone:', '').trim();" +
                    "        else if (l.indexOf('Area Name:') === 0) cArea = l.replace('Area Name:', '').trim();" +
                    "        else if (l.indexOf('Building Name:') === 0) cBldg = l.replace('Building Name:', '').trim();" +
                    "        else if (l.indexOf('Room / Villa Number:') === 0) cRoom = l.replace('Room / Villa Number:', '').trim();" +
                    "        else if (l.indexOf('Instructions / Note:') === 0) cNote = l.replace('Instructions / Note:', '').trim();" +
                    "        else if (l.indexOf('Subtotal:') === 0) sub = l.replace('Subtotal:', '').trim();" +
                    "        else if (l.indexOf('GST') === 0 || l.indexOf('VAT') === 0) { var sp = l.split(':'); vat = sp[1] ? sp[1].trim() : '0'; }" +
                    "        else if (l.indexOf('Delivery Charge:') === 0) delChg = l.replace('Delivery Charge:', '').trim();" +
                    "        else if (l.indexOf('Grand Total:') === 0) gTot = l.replace('Grand Total:', '').trim();" +
                    "        else if (l.indexOf('Order:') === 0 && l.indexOf('ONLINE') !== -1) payMode = 'ONLINE' + (l.indexOf('UTR:') > -1 ? ' UTR ' + l.split('UTR:')[1].split(')')[0].trim() : '');" +
                    "        else if (/^\\d+x\\s+/i.test(l) || /^•\\s*\\d+x/i.test(l)) items.push(l.replace(/^•\\s*/, ''));" +
                    "      });" +
                    "      var fullAddr = [cBldg, cRoom, cArea].filter(Boolean).join(', ') || '-';" +
                    "      var nowStr = new Date().toLocaleDateString() + '  ' + new Date().toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'});" +
                    "      var itemTxt = items.length ? items.join('\\n') : '1x Standard Order Items       ' + sub;" +
                    "      var raw = RES_FULL + '\\n' + RES_ADDR + '\\nTRN: ' + RES_TRN + '\\n--------------------------------\\n   TAX INVOICE / ORDER RECEIPT  \\n--------------------------------\\nOrder No : #' + ordId + '\\nDate     : ' + nowStr + '\\nType     : DELIVERY (' + (payMode.indexOf('ONLINE') !== -1 ? payMode : 'COD') + ')\\n--------------------------------\\nCUSTOMER DETAILS:\\nName     : ' + cName + '\\nPhone    : ' + cPhone + '\\nAddress  : ' + fullAddr + '\\nNote     : ' + cNote + '\\n--------------------------------\\nITEMS:\\n' + itemTxt + '\\n--------------------------------\\nSubtotal        : ' + sub + '\\nVAT (5%)        : ' + vat + '\\nDelivery Charge : ' + delChg + '\\n================================\\nGRAND TOTAL     : ' + gTot + '\\n================================\\nPayment: ' + payMode + '\\n--------------------------------\\n    Thank You For Ordering!     \\n     Powered by Bharat POS System      \\n\\n\\n';" +
                    "      var html = '<html><body style=\"font-family:monospace;width:280px;margin:0 auto;padding:8px;color:#000;font-size:12px;\"><div style=\"text-align:center;font-weight:bold;font-size:16px;\">' + RES_FULL + '</div><div style=\"text-align:center;font-size:11px;\">' + RES_ADDR + '<br>TRN: ' + RES_TRN + '</div><hr style=\"border-top:1px dashed #000;\"><div style=\"text-align:center;font-weight:bold;\">TAX INVOICE / ORDER RECEIPT</div><hr style=\"border-top:1px dashed #000;\"><div><b>Order No:</b> #' + ordId + '<br><b>Date:</b> ' + nowStr + '<br><b>Payment:</b> ' + payMode + '</div><hr style=\"border-top:1px dashed #000;\"><div><b>CUSTOMER:</b><br>Name: ' + cName + '<br>Phone: ' + cPhone + '<br>Address: ' + fullAddr + '<br>Note: ' + cNote + '</div><hr style=\"border-top:1px dashed #000;\"><pre style=\"font-family:monospace;white-space:pre-wrap;margin:4px 0;\">' + itemTxt + '</pre><hr style=\"border-top:1px dashed #000;\"><div>Subtotal: ' + sub + '<br>VAT (5%): ' + vat + '<br>Delivery: ' + delChg + '</div><div style=\"border-top:2px solid #000;border-bottom:2px solid #000;padding:4px 0;margin:6px 0;font-weight:bold;font-size:14px;\">GRAND TOTAL: ' + gTot + '</div><div style=\"text-align:center;margin-top:8px;\">Thank You For Ordering!<br><b>Powered by Bharat POS System</b></div></body></html>';" +
                    "      if (window.TastroPrinter) window.TastroPrinter.printBill(raw, html);" +
                    "    };" +
                    "    window.tastroBeep = function() {" +
                    "      if (localStorage.getItem('tastro_pos_snd') === 'OFF') return;" +
                    "      try { var ctx = new (window.AudioContext || window.webkitAudioContext)(); [587.33, 783.99, 1046.50, 587.33, 783.99, 1046.50].forEach(function(freq, i) { var t = ctx.currentTime + (i * 0.35); var osc = ctx.createOscillator(); var gain = ctx.createGain(); osc.type = 'sine'; osc.frequency.setValueAtTime(freq, t); gain.gain.setValueAtTime(0.45, t); gain.gain.exponentialRampToValueAtTime(0.001, t + 0.33); osc.connect(gain); gain.connect(ctx.destination); osc.start(t); osc.stop(t + 0.34); }); } catch(e) {}" +
                    "    };" +
                    "    var sndBtn = document.getElementById('t-snd-btn');" +
                    "    if (localStorage.getItem('tastro_pos_snd') === 'OFF') { sndBtn.innerText = '🔕 Sound: OFF'; sndBtn.classList.add('off'); }" +
                    "    sndBtn.onclick = function() { var cur = localStorage.getItem('tastro_pos_snd') === 'OFF' ? 'ON' : 'OFF'; localStorage.setItem('tastro_pos_snd', cur); sndBtn.innerText = cur === 'ON' ? '🔔 Sound: ON' : '🔕 Sound: OFF'; sndBtn.classList.toggle('off', cur === 'OFF'); if (cur === 'ON') window.tastroBeep(); };" +
                    "    var prtBtn = document.getElementById('t-prt-btn');" +
                    "    if (localStorage.getItem('tastro_pos_prt') === 'OFF') { prtBtn.innerText = '🖨️ Auto-Print: OFF'; prtBtn.classList.add('off'); }" +
                    "    prtBtn.onclick = function() { var cur = localStorage.getItem('tastro_pos_prt') === 'OFF' ? 'ON' : 'OFF'; localStorage.setItem('tastro_pos_prt', cur); prtBtn.innerText = cur === 'ON' ? '🖨️ Auto-Print: ON' : '🖨️ Auto-Print: OFF'; prtBtn.classList.toggle('off', cur === 'OFF'); };" +
                    "    document.getElementById('t-rep-btn').onclick = function() { var log = JSON.parse(localStorage.getItem('tastro_pos_counts') || '{\"rdy\":[],\"way\":[],\"del\":[],\"can\":[],\"sales\":{},\"payModes\":{},\"seen\":[],\"riders\":{}}'); var tot = 0; Object.keys(log.sales || {}).forEach(function(k){ if ((log.can||[]).indexOf(k) === -1) tot += Number(log.sales[k] || 0); }); var rep = '📊 *' + RES_FULL + ' - DAILY POS REPORT*\\n📅 Date: ' + new Date().toLocaleDateString() + '\\n📦 Total Orders: ' + log.seen.length + '\\n📦 Ready: ' + log.rdy.length + '\\n🛵 On Way: ' + log.way.length + '\\n✅ Delivered: ' + log.del.length + '\\n❌ Cancelled: ' + (log.can||[]).length + '\\n💰 *TOTAL SALES: AED ' + tot + '*'; var sold = {}; Object.keys(log.items || {}).forEach(function(id){ if ((log.can||[]).indexOf(id) > -1) return; log.items[id].forEach(function(t){ var p = t.match(/^([0-9]+)x (.*) - $/); if (p) sold[p[2]] = (sold[p[2]] || 0) + Number(p[1]); }); }); Object.keys(sold).forEach(function(n){ rep += '\\n• ' + sold[n] + 'x ' + n; }); window.location.href = 'whatsapp://send?phone=' + OWNER_PHONE + '&text=' + encodeURIComponent(rep); };" +
                    "    window.sosAsk = function(yes) {" +
                    "      if (document.getElementById('sos-ask')) return;" +
                    "      var el = function(css, txt) { var e = document.createElement('div'); e.style.cssText = css; if (txt) e.textContent = txt; return e; };" +
                    "      var bg = el('position:fixed;top:0;left:0;right:0;bottom:0;z-index:2147483647;background:rgba(0,0,0,.55);display:flex;align-items:center;justify-content:center;padding:24px'); bg.id = 'sos-ask';" +
                    "      var box = el('background:#f6f4ef;border-radius:20px;padding:22px;width:100%;max-width:320px;text-align:center;font-family:sans-serif;color:#1c1917');" +
                    "      box.appendChild(el('font-size:19px;font-weight:800;margin-bottom:8px', 'Reset all data?'));" +
                    "      box.appendChild(el('font-size:14px;margin-bottom:18px', 'All order counts and sales will be cleared.'));" +
                    "      var row = el('display:flex;gap:10px');" +
                               "      var no = el('flex:1;padding:12px;border-radius:12px;border:1.5px solid #14532d;color:#14532d;font-weight:700', 'Cancel');" +
                    "      var ok = el('flex:1;padding:12px;border-radius:12px;background:#b91c1c;color:#fff;font-weight:700', 'Reset');" +
                    "      no.onclick = function() { bg.remove(); }; ok.onclick = function() { bg.remove(); yes(); };" +
                    "      row.appendChild(no); row.appendChild(ok); box.appendChild(row); bg.appendChild(box); document.body.appendChild(bg);" +
                    "    };" +
                          "    document.getElementById('t-rst-btn').onclick = function() { window.sosAsk(function(){ var msgs = document.querySelectorAll('.bubble .message, .message'); var ignored = []; msgs.forEach(function(m) { var mt = (m.innerText || '').match(/#(\\d+)/); if (mt && ignored.indexOf(mt[1]) === -1) ignored.push(mt[1]); }); localStorage.setItem('tastro_pos_ignored', JSON.stringify(ignored)); localStorage.setItem('tastro_pos_counts', JSON.stringify({dateStr: new Date().toDateString(), rdy:[], way:[], del:[], can:[], sales:{}, payModes:{}, seen:[], riders:{}})); window.tastroRenderCounts(); }); };" +
                    "  }" +
                    "  window.tastroOpenRiderLog = function() {" +
                    "    var todayStr = new Date().toDateString();" +
                    "    var log = JSON.parse(localStorage.getItem('tastro_pos_counts') || '{\"rdy\":[],\"way\":[],\"del\":[],\"can\":[],\"sales\":{},\"payModes\":{},\"seen\":[],\"riders\":{}}');" +
                    "    if (log.dateStr && log.dateStr !== todayStr) { log = { dateStr: todayStr, rdy:[], way:[], del:[], can:[], sales:{}, payModes:{}, seen:[], riders:{} }; localStorage.setItem('tastro_pos_counts', JSON.stringify(log)); }" +
                    "    log.dateStr = todayStr; localStorage.setItem('tastro_pos_counts', JSON.stringify(log));" +
                    "    document.getElementById('t-rider-back-btn').style.display = 'none';" +
                    "    document.getElementById('t-rider-head-title').innerText = '🛵 Rider Cash & Order Hisab';" +
                    "    var rMap = log.riders || {}; var allCash = 0; var allOnline = 0;" +
                    "    var body = document.getElementById('t-rider-log-body'); body.innerHTML = '';" +
                    "    RIDERS.forEach(function(r) {" +
                    "      var list = (rMap[r.name] || []).filter(function(oid) { return (log.can || []).indexOf(oid) === -1; });" +
                    "      var rCash = 0; var rOnline = 0; var delCnt = 0;" +
                    "      list.forEach(function(oid) {" +
                    "        var amt = Number((log.sales || {})[oid] || 0);" +
                    "        var mode = (log.payModes || {})[oid] || 'CASH';" +
                    "        if ((log.del || []).indexOf(oid) !== -1) delCnt++;" +
                    "        if (mode === 'ONLINE') { rOnline += amt; allOnline += amt; } else { rCash += amt; allCash += amt; }" +
                    "      });" +
                    "      var box = document.createElement('div');" +
                    "      box.style.cssText = 'background:#fff;border:1.5px solid #14532d;border-radius:12px;padding:11px 13px;cursor:pointer;';" +
                    "      box.innerHTML = '<div style=\"display:flex;justify-content:space-between;align-items:center;margin-bottom:5px;\"><strong style=\"font-size:14px;color:#14532d;\">🛵 ' + r.name + ' ›</strong><span style=\"font-size:11px;font-weight:800;background:#14532d;color:#fff;padding:2px 8px;border-radius:999px;\">Delivered: ' + delCnt + ' / ' + list.length + '</span></div><div style=\"display:flex;gap:12px;font-size:12px;font-weight:800;\"><span style=\"color:#92400e;\">💵 Cash: AED ' + rCash + '</span><span style=\"color:#1e40af;\">💳 Online: AED ' + rOnline + '</span></div>';" +
                    "      box.onclick = function() {" +
                                        "        document.getElementById('t-rider-back-btn').style.display = 'inline-block';" +
                    "        document.getElementById('t-rider-head-title').innerText = '🛵 ' + r.name + ' • Order Slips';" +
                    "        document.getElementById('t-rider-top-totals').innerHTML = '<span>💵 Cash: AED ' + rCash + '</span><span>💳 Online: AED ' + rOnline + '</span>';" +
                    "        body.innerHTML = '';" +
                    "        if (!list.length) { body.innerHTML = '<div style=\"text-align:center;color:#78716c;padding:20px;\">Aaj koi order nahi hai</div>'; return; }" +
                    "        list.forEach(function(oid) {" +
                    "          var amt = Number((log.sales || {})[oid] || 0);" +
                    "          var mode = (log.payModes || {})[oid] || 'CASH';" +
                    "          var isDel = (log.del || []).indexOf(oid) !== -1;" +
                    "          body.innerHTML += '<div style=\"background:#fff;border:1.5px solid #14532d;border-radius:12px;padding:10px 12px;\"><div style=\"display:flex;justify-content:space-between;align-items:center;margin-bottom:4px;\"><strong style=\"font-size:14px;color:#1c1917;\">Order #' + oid + ' • AED ' + amt + '</strong><span style=\"font-size:10px;font-weight:800;padding:2px 6px;border-radius:5px;background:' + (mode==='ONLINE'?'#dbeafe;color:#1e40af':'#fef3c7;color:#92400e') + '\">' + mode + '</span></div><div style=\"font-size:11.5px;font-weight:800;color:' + (isDel?'#15803d':'#ea580c') + '\">' + (isDel?'✅ Delivered':'⏳ Baaki (Pending)') + '</div></div>';" +
                    "        });" +
                    "      };" +
                    "      body.appendChild(box);" +
                    "    });" +
                    "    document.getElementById('t-rider-top-totals').innerHTML = '<span>💵 Total Cash: AED ' + allCash + '</span><span>💳 Card / Online: AED ' + allOnline + '</span>';" +
                    "    document.getElementById('tastro-rider-modal').style.display = 'flex';" +
                    "  };" +
                    "  window.tastroRenderCounts = function() {" +
                    "    var log = JSON.parse(localStorage.getItem('tastro_pos_counts') || '{\"rdy\":[],\"way\":[],\"del\":[],\"can\":[],\"sales\":{},\"payModes\":{},\"seen\":[],\"riders\":{}}');" +
                    "    var f = function(n) { return n < 10 ? '0' + n : '' + n; };" +
                    "    document.getElementById('t-rdy-cnt').innerText = f(log.rdy.length);" +
                    "    document.getElementById('t-way-cnt').innerText = f(log.way.length);" +
                    "    document.getElementById('t-del-cnt').innerText = f(log.del.length);" +
                    "    document.getElementById('t-tot-cnt').innerText = f(log.seen.length);" +
                    "    document.getElementById('t-can-cnt').innerText = f((log.can||[]).length);" +
                    "    var tot = 0; Object.keys(log.sales || {}).forEach(function(k){ if ((log.can||[]).indexOf(k) === -1) tot += Number(log.sales[k] || 0); });" +
                    "    document.getElementById('t-sales-box').innerHTML = '<span>💰 SALES: ' + tot + '</span>';" +
                    "  };" +
                      "  if (!window.tastroInstantTap) {" +
                    "    window.tastroInstantTap = true;" +
                    "    document.addEventListener('click', function(e) {" +
                    "      var btn = e.target.closest('button, .reply-markup-button');" +
                    "      if (!btn || btn.classList.contains('tastro-rider-btn') || btn.classList.contains('tastro-print-btn')) return;" +
                    "      var bTxt = (btn.innerText || '').toUpperCase();" +
                    "      var bubble = btn.closest('.bubble, .message-list-item, .messages-container > div');" +
                    "      var mTxt = bubble ? (bubble.innerText || '') : ''; var match = mTxt.match(/#(\\d+)/); if (!match) return; var id = match[1];" +
                    "      var log = JSON.parse(localStorage.getItem('tastro_pos_counts') || '{\"rdy\":[],\"way\":[],\"del\":[],\"can\":[],\"sales\":{},\"payModes\":{},\"seen\":[],\"riders\":{}}');" +
                    "      if ((log.can||[]).indexOf(id) !== -1) return;" +
                    "      if (!log.payModes) log.payModes = {};" +
                    "      var amtM = mTxt.match(/Grand Total:\\s*(?:AED|₹)\\s*(\\d+)/i); if (amtM) { log.sales[id] = Number(amtM[1]); (log.items || (log.items = {}))[id] = mTxt.match(/[0-9]+x .*? - /g) || []; }" +
                    "      log.payModes[id] = (mTxt.indexOf('ONLINE') !== -1 || mTxt.indexOf('CARD') !== -1) ? 'ONLINE' : 'CASH';" +
                    "      if (bTxt.indexOf('READY') !== -1) { if (log.rdy.indexOf(id) === -1) log.rdy.push(id); btn.classList.add('tastro-step-done'); }" +
                    "      else if (bTxt.indexOf('WAY') !== -1) { if (log.way.indexOf(id) === -1) log.way.push(id); btn.classList.add('tastro-step-done'); }" +
                    "      else if (bTxt.indexOf('DELIVERED') !== -1) { if (log.del.indexOf(id) === -1) log.del.push(id); btn.classList.add('tastro-step-done'); }" +
                    "      else return;" +
                    "      localStorage.setItem('tastro_pos_counts', JSON.stringify(log)); window.tastroRenderCounts();" +
                    "    }, false);" +
                    "  }" +
                                              "    var t0 = Date.now(); var cv = setInterval(function() {" +
                    "      var a = document.querySelector('#auth-pages, .auth-pages'); var login = a && a.getClientRects().length > 0;" +
                    "      if (login || (document.querySelector('.bubble') && document.getElementById('t-rst-btn')) || Date.now() - t0 > 8000) { clearInterval(cv); setTimeout(function(){ window.TastroPrinter.hideCover(); }, login ? 0 : 900); }" +
                    "    }, 200);" +
                    "  if (!window.tastroFit) {" +
                    "    window.tastroFit = function() { var w = document.getElementById('tastro-pos-wrap'); if (w) document.documentElement.style.setProperty('--tastro-top', w.offsetHeight + 'px'); };" +
                    "    window.addEventListener('resize', window.tastroFit);" +
                    "    setInterval(window.tastroFit, 1000);" +
                    "  }" +
                    "  window.tastroFit();" +
                    "  if (!window.tastroCounterLoop) {" +
                    "    window.tastroCounterLoop = setInterval(function() {" +
                    "      if (document.hidden) return;" +
                    "      var log = JSON.parse(localStorage.getItem('tastro_pos_counts') || '{\"rdy\":[],\"way\":[],\"del\":[],\"can\":[],\"sales\":{},\"payModes\":{},\"seen\":[],\"riders\":{}}');" +
                    "      if (!log.riders) log.riders = {}; if (!log.payModes) log.payModes = {};" +
                    "      var ignored = JSON.parse(localStorage.getItem('tastro_pos_ignored') || '[]');" +
                    "      document.querySelectorAll('.bubble').forEach(function(b) {" +
                                  "        var msgEl = b.querySelector('.message') || b; var raw = msgEl.textContent; if (msgEl._raw !== raw) { msgEl._txt = msgEl.innerText || ''; msgEl._raw = msgEl._txt ? raw : null; } var txt = msgEl._txt;" +
                    "        if (txt.indexOf('You created a group') !== -1 || txt.indexOf('Groups can have:') !== -1 || txt.indexOf('added ') !== -1) { b.style.display = 'none'; return; }" +
                    "        var match = txt.match(/#(\\d+)/);" +
                    "        if (match) {" +
                    "          var id = match[1];" +
                    "          if (txt.indexOf('Cancelled') !== -1 || txt.indexOf('Slip Removed') !== -1 || txt.indexOf('❌ Order') !== -1) b.classList.add('tastro-cancelled-card');" +
                    "          if (ignored.indexOf(id) === -1) {" +
                    "            if (txt.indexOf('Cancelled') !== -1 || txt.indexOf('Slip Removed') !== -1 || txt.indexOf('❌ Order') !== -1) {" +
                    "              if (log.seen.indexOf(id) === -1) log.seen.push(id); if (log.can.indexOf(id) === -1) log.can.push(id); delete log.sales[id];" +
                    "              log.rdy = log.rdy.filter(function(x){ return x !== id; }); log.way = log.way.filter(function(x){ return x !== id; }); log.del = log.del.filter(function(x){ return x !== id; });" +
                    "            } else if (txt.indexOf('New Order -') !== -1 && log.can.indexOf(id) === -1) {" +
                    "              if (log.seen.indexOf(id) === -1) { log.seen.push(id); if (window.tastroBeep) window.tastroBeep(); if (localStorage.getItem('tastro_pos_prt') !== 'OFF' && window.tastroBuildAndPrint) window.tastroBuildAndPrint(txt); }" +
                    "              var amtM = txt.match(/Grand Total:\\s*(?:AED|₹)\\s*(\\d+)/i); if (amtM) { log.sales[id] = Number(amtM[1]); (log.items || (log.items = {}))[id] = txt.match(/[0-9]+x .*? - /g) || []; }" +
                    "              log.payModes[id] = (txt.indexOf('ONLINE') !== -1 || txt.indexOf('CARD') !== -1) ? 'ONLINE' : 'CASH';" +
                    "            }" +
                    "          }" +
                    "          b.querySelectorAll('.reply-markup-button').forEach(function(rb) {" +
                    "            var uTxt = (rb.innerText || '').toUpperCase();" +
                    "            if ((uTxt.indexOf('READY') !== -1 && log.rdy.indexOf(id) !== -1) || (uTxt.indexOf('WAY') !== -1 && log.way.indexOf(id) !== -1) || (uTxt.indexOf('DELIVERED') !== -1 && log.del.indexOf(id) !== -1)) rb.classList.add('tastro-step-done');" +
                    "          });" +
                    "          if (txt.indexOf('New Order -') !== -1 && !b.querySelector('.tastro-rider-row')) {" +
                    "            var targetBox = b.querySelector('.reply-markup') || b.querySelector('.bubble-content') || b;" +
                    "            var row = document.createElement('div'); row.className = 'tastro-rider-row';" +
                    "            RIDERS.forEach(function(r) {" +
                    "              var rb = document.createElement('div'); rb.className = 'tastro-rider-btn';" +
                    "              var isAlready = (log.riders[r.name] || []).indexOf(id) !== -1;" +
                    "              rb.innerText = isAlready ? ('✓ ' + r.name) : ('🛵 ' + r.name);" +
                    "              if (isAlready) rb.classList.add('sent');" +
                    "              rb.onclick = function(ev) {" +
                    "                ev.stopPropagation(); rb.classList.add('sent'); rb.innerText = '✓ ' + r.name;" +
                    "                var curLog = JSON.parse(localStorage.getItem('tastro_pos_counts') || '{\"rdy\":[],\"way\":[],\"del\":[],\"can\":[],\"sales\":{},\"payModes\":{},\"seen\":[],\"riders\":{}}');" +
                    "                if (!curLog.riders) curLog.riders = {};" +
                    "                Object.keys(curLog.riders).forEach(function(k) { curLog.riders[k] = curLog.riders[k].filter(function(x){ return x !== id; }); });" +
                    "                if (!curLog.riders[r.name]) curLog.riders[r.name] = [];" +
                    "                curLog.riders[r.name].push(id);" +
                    "                localStorage.setItem('tastro_pos_counts', JSON.stringify(curLog));" +
                    "                window.location.href = 'whatsapp://send?phone=' + r.phone + '&text=' + encodeURIComponent((msgEl.innerText || '').trim());" +
                    "              };" +
                    "              row.appendChild(rb);" +
                    "            });" +
                    "            targetBox.appendChild(row);" +
                    "            var pBtn = document.createElement('div'); pBtn.className = 'tastro-print-btn'; pBtn.innerText = '🖨️ Print Bill Receipt';" +
                    "            pBtn.onclick = function(ev) { ev.stopPropagation(); if (window.tastroBuildAndPrint) window.tastroBuildAndPrint(msgEl.innerText || ''); };" +
                    "            targetBox.appendChild(pBtn);" +
                    "          }" +
                    "        }" +
                    "      });" +
                    "      localStorage.setItem('tastro_pos_counts', JSON.stringify(log)); window.tastroRenderCounts();" +
                    "    }, 1000);" +
                    "  }" +
                    "})();";
                view.evaluateJavascript(js, null);
            }
        });
        webView.loadUrl(GROUP_URL);
    }

    @Override
    public void onBackPressed() {}
}
