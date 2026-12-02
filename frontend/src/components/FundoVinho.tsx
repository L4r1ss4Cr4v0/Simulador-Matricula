export function FundoVinho({ brasao = "direita" }: { brasao?: "direita" | "centro" }) {
  return (
    <div aria-hidden className="pointer-events-none absolute inset-0 -z-10 overflow-hidden bg-[linear-gradient(118deg,#240606_0%,#4a1010_48%,#781d1c_100%)]">
      <img
        src="/logo-utm-grande.webp"
        alt=""
        className={
          brasao === "direita"
            ? "absolute top-1/2 -right-20 h-[150%] w-auto -translate-y-1/2 opacity-[0.09] mix-blend-luminosity max-md:hidden"
            : "absolute top-1/2 left-1/2 h-[118%] w-auto -translate-x-1/2 -translate-y-1/2 opacity-[0.08] mix-blend-luminosity"
        }
      />
      <span className="absolute inset-0 bg-[#9a2a27]/45" style={{ clipPath: "polygon(0 72%, 46% 100%, 0 100%)" }} />
      <span className="absolute inset-0 bg-[#9a2a27]/25" style={{ clipPath: "polygon(100% 0, 100% 30%, 70% 0)" }} />
    </div>
  );
}

