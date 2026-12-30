import {createHash} from "node:crypto";
import {readFileSync} from "node:fs";
import {expect,test} from "@playwright/test";

const APPROVED_TARHAL_LOGO_SHA256="b10d348e0f36a2d9e67d0ec1d5e06f69cf94742b7a24d5075dd8f0a4dfa8f3da";

test("external shell uses the exact approved original Tarhal logo asset",()=>{
  const logoBytes=readFileSync(new URL("../public/brand/tarhal-logo-original.webp",import.meta.url));
  expect(createHash("sha256").update(logoBytes).digest("hex")).toBe(APPROVED_TARHAL_LOGO_SHA256);
});

test("external web shell loads the original Tarhal logo in Arabic RTL on desktop and mobile",async({page},testInfo)=>{
  await page.setViewportSize({width:1440,height:900});
  await page.goto("/");
  await expect(page.locator("html")).toHaveAttribute("dir","rtl");
  await expect(page.getByRole("heading",{name:"كل أعمال السفر في مكان واحد",level:2})).toBeVisible();
  const logo=page.getByRole("img",{name:"شعار ترحال للسفريات والسياحة"});
  await expect(logo).toBeVisible();
  await expect(logo).toHaveAttribute("src","/brand/tarhal-logo-original.webp");
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.complete&&img.naturalWidth>0&&img.naturalHeight>0)).toBe(true);
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.getBoundingClientRect().height)).toBeGreaterThan(0);
  await page.screenshot({path:testInfo.outputPath("tarhal-logo-desktop.png"),fullPage:true});

  await page.setViewportSize({width:390,height:844});
  await expect(logo).toBeVisible();
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.complete&&img.naturalWidth>0&&img.naturalHeight>0)).toBe(true);
  await expect.poll(()=>logo.evaluate((img:HTMLImageElement)=>img.getBoundingClientRect().height)).toBeGreaterThan(0);
  await page.screenshot({path:testInfo.outputPath("tarhal-logo-mobile.png"),fullPage:true});
});

test("navigation remains usable at desktop width",async({page})=>{
  await page.setViewportSize({width:1440,height:900});
  await page.goto("/");
  await page.getByRole("button",{name:"التقارير والتحليلات"}).click();
  await expect(page.getByRole("heading",{name:"التقارير والتحليلات",level:2})).toBeVisible();
});