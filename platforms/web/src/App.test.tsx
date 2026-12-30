import {describe,expect,it} from "vitest";
import {render,screen} from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import App from "./App";

describe("Tarhal web foundation",()=>{
  it("renders the unchanged original Tarhal logo in the Arabic RTL external shell",()=>{
    render(<App/>);
    expect(document.documentElement).toHaveAttribute("dir","rtl");
    const logo=screen.getByRole("img",{name:"شعار ترحال للسفريات والسياحة"});
    expect(logo).toHaveAttribute("src","/brand/tarhal-logo-original.webp");
    expect(logo).toBeVisible();
    expect(screen.getByRole("heading",{name:"كل أعمال السفر في مكان واحد",level:2})).toBeInTheDocument();
  });
  it("navigates between module entry points without inventing data",async()=>{
    const user=userEvent.setup();
    render(<App/>);
    await user.click(screen.getByRole("button",{name:"الحجوزات"}));
    expect(screen.getByRole("heading",{name:"الحجوزات",level:2})).toBeInTheDocument();
    expect(screen.getByText(/لن تظهر بيانات وهمية/)).toBeInTheDocument();
  });
});