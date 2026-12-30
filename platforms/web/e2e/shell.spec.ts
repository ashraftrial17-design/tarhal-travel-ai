import {expect,test} from "@playwright/test";
test("external web shell loads the exact original Tarhal logo in Arabic RTL on desktop and mobile",async({page})=>{
  await page.setViewportSize({width:1440,height:900});
  await page.goto("/");
  await expect(page.locator("html")).toHaveAttribute("dir","rtl");
  await expect(page.getByRole("heading",{name:"كل أعمال السفر في مكان واحد",level:2})).toBeVisible();
  const logo=page.getByRole("img",{name:"شعار ترحال للسفريات والسياحة"});
  await expect(logo).toBeVisible();
  await expect(logo).toHaveAttribute("src","/brand/tarhal-logo-original.webp");
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.complete&&img.naturalWidth>0&&img.naturalHeight>0)).toBe(true);
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.getBoundingClientRect().height)).toBeGreaterThan(0);

  await page.setViewportSize({width:390,height:844});
  await expect(logo).toBeVisible();
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.complete&&img.naturalWidth>0&&img.naturalHeight>0)).toBe(true);
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.getBoundingClientRect().height)).toBeGreaterThan(0);
});
test("navigation remains usable at desktop width",async({page})=>{
  await page.setViewportSize({width:1440,height:900});
  await page.goto("/");
  await page.getByRole("button",{name:"التقارير والتحليلات"}).click();
  await expect(page.getByRole("heading",{name:"التقارير والتحليلات",level:2})).toBeVisible();
});