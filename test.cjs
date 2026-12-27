const {chromium}=require('playwright')
const assert=require('node:assert/strict')
;(async()=>{
 const browser=await chromium.launch({executablePath:process.env.CHROMIUM || undefined})
 try {
  const page=await browser.newPage({viewport:{width:320,height:640}})
  page.setDefaultTimeout(2500)
  page.on('pageerror',err=>{throw err})
  page.on('dialog',()=>{throw Error('Blocking dialog')})
  await page.addInitScript(()=>{
   Date.now=()=>Number(sessionStorage.time||1000000)
   window.Android={awake(){},stopped:t=>window.stopped===t,controlsVisible:()=>!window.hiddenControls,muted:()=>!!window.muted,canAlert:()=>!!window.exact,schedule(t,restoring){sessionStorage.end=t;window.restored=restoring},cancel(){delete sessionStorage.end},beep(){window.rang=true}}
  })
  // Give storage a stable origin across immediate reloads. Playwright
  // serves the packaged page from disk without starting a server.
  const url='https://eieruhr.test/index.html'
  await page.route(url,route=>route.fulfill({path:__dirname+'/web/index.html'}))
  await page.goto(url)
  assert.equal(await page.locator("html").getAttribute("lang"),"de")
  assert.equal(await page.locator("[data-action=yolk][aria-pressed=true]").innerText(),"Wachsweich")
  const click=(id,i='')=>page.locator('[data-action="'+id+'"]'+(i===''?'':'[data-index="'+i+'"]')).click()
  const advance=sec=>page.evaluate(n=>{sessionStorage.time=Date.now()+1000*n;tick()},sec)
  const clock=()=>page.locator('#clock').innerText()
  const saved=()=>page.evaluate(()=>JSON.parse(localStorage.egg))
  for(const size of [19,28,38]){
   await page.evaluate(px=>document.body.style.fontSize=px+'px',size)
   assert(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth && [...document.querySelectorAll('button')].every(b=>b.offsetHeight>=48)))
  }
  await click('size',2);await click('yolk',0);await click('start')
  await advance(5);await click('boil');assert.equal((await saved()).phase,'heat')
  await advance(355);await page.reload();assert.equal(await clock(),'6:00')
  assert.match(await page.locator('#warning').innerText(),/sprudelnd kocht/)
  await click('stop');assert.equal(await page.locator('#warning').innerText(),'');await click('keep')
  await click('boil');assert.equal(await clock(),'4:00')
  assert.match(await page.locator('#warning').innerText(),/Alarm nur/)
  assert.equal(await page.evaluate(()=>+sessionStorage.end-Date.now()),240000)
  await page.evaluate(()=>{window.exact=true;window.hiddenControls=true;tick()})
  assert.equal(await page.locator('#warning').innerText(),'Alarm in der App ausschalten.')
  await page.evaluate(()=>{window.muted=true;tick()})
  assert.equal(await page.locator('#warning').innerText(),'Alarm stumm.')
  await page.evaluate(()=>delete sessionStorage.end)
  await page.reload()
  assert(await page.evaluate(()=>window.restored && +sessionStorage.end===Date.now()+240000))
  assert.match(await page.locator('#warning').innerText(),/Alarm nur/)
  await click('stop');await advance(5);assert.equal(await clock(),'3:55')
  await advance(235);assert(await page.evaluate(()=>window.rang))
  await click('quiet');await click('soft')
  await page.reload();await click('start');assert.equal(await clock(),'10:15')
  await advance(614);assert.equal(await clock(),'0:01');await advance(1);assert.equal((await saved()).phase,'done')
  await page.reload();assert.equal((await saved()).phase,'done')
  await page.evaluate(()=>{window.stopped=+sessionStorage.end;tick()})
  assert.equal((await saved()).phase,'rate');await click('firm')
  await click('size',1);await click('start');assert.equal(await clock(),'9:30')
  await click('stop');await click('keep');assert.equal(await clock(),'9:30')
  await click('stop');await click('cancel');assert.equal(await page.evaluate(()=>sessionStorage.end),undefined)
  await click('reset');await click('back');assert.equal((await saved()).boil,360)
  await click('reset');await click('clear');await page.reload()
  assert.equal((await saved()).boil,0)
  assert.equal((await saved()).size,1)
  assert.equal((await saved()).yolk,0)
  assert.equal((await saved()).tunes.LSoft,0)
  await click('yolk',1);await click('start');await advance(300);await click('boil')
  assert.equal(await clock(),'5:00')
  assert.equal((await saved()).boil,300)
  await click('stop');await click('cancel')
  // Existing installs keep their measured warm-up and per-setting feedback.
  await page.evaluate(()=>{localStorage.egg=JSON.stringify({size:2,yolk:0,boil:360,tunes:{LSoft:-15},phase:'home'})})
  await page.reload()
  await click('start');assert.equal(await clock(),'9:45')
  await click('stop');await click('cancel')
  // Every additional minute of heating adds a full minute to the alarm.
  for(const [i,times] of [[0,[180,270,450]],[1,[210,300,480]],[2,[240,330,510]],[3,[270,360,540]]]){
   for(const [j,seconds] of times.entries()){
    for(const warmup of [120,360,600]){
     await page.evaluate(([size,yolk,boil])=>{localStorage.egg=JSON.stringify({size,yolk,boil,tunes:{},phase:'home'})},[i,j,warmup])
     await page.reload()
     await click('start')
     assert.equal(await page.evaluate(()=>+sessionStorage.end-Date.now()),1000*(seconds+warmup))
    }
   }
  }
  console.log('Cooking flow and 36 preset/warm-up combinations passed')
 }finally{await browser.close()}
})()
