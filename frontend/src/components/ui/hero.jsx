import React from 'react';
import { motion } from 'motion/react';

// --- Custom SVG Components for Hand-Drawn Accents (Adapted to NIYOJANA Gold & Burgundy) ---

const ArrowGoldLeft = () => (
  <svg viewBox="0 0 100 100" className="w-full h-full text-[#D4AF7A] stroke-current overflow-visible" fill="none" strokeWidth="6" strokeLinecap="round" strokeLinejoin="round">
    <path d="M10,90 C 10,40 40,20 60,50 C 70,65 80,75 95,70" />
    <path d="M80,55 L95,70 L85,85" />
  </svg>
);

const ArrowGoldRight = () => (
  <svg viewBox="0 0 100 100" className="w-full h-full text-[#D4AF7A] stroke-current overflow-visible" fill="none" strokeWidth="6" strokeLinecap="round" strokeLinejoin="round">
    <path d="M90,10 C 80,60 60,80 40,60 C 20,40 40,20 60,30 C 80,40 70,70 50,80" />
    <path d="M65,75 L50,80 L55,65" />
  </svg>
);

const ArrowBurgundy1 = () => (
  <svg viewBox="0 0 100 100" className="w-full h-full text-[#581825] stroke-current overflow-visible" fill="none" strokeWidth="5" strokeLinecap="round" strokeLinejoin="round">
    <path d="M20,80 Q 40,20 80,40" />
    <path d="M60,20 L80,40 L50,60" />
  </svg>
);

const ArrowBurgundy2 = () => (
  <svg viewBox="0 0 100 100" className="w-full h-full text-[#581825] stroke-current overflow-visible" fill="none" strokeWidth="5" strokeLinecap="round" strokeLinejoin="round">
    <path d="M20,80 Q 40,20 80,40" />
    <path d="M60,20 L80,40 L50,60" />
  </svg>
);

const CircularBadge = ({ onClick }) => (
  <div
    onClick={onClick}
    className="relative w-28 h-28 md:w-36 md:h-36 bg-[#D4AF7A] rounded-full flex items-center justify-center shadow-xl rotate-12 hover:scale-105 transition-transform cursor-pointer border-[3px] border-[#360F1A]/10"
    title="Explore NIYOJANA"
  >
    <div className="absolute inset-1 animate-[spin_12s_linear_infinite]">
      <svg viewBox="0 0 100 100" className="w-full h-full">
        <path id="circlePath" d="M 50, 50 m -36, 0 a 36,36 0 1,1 72,0 a 36,36 0 1,1 -72,0" fill="none" />
        <text className="text-[10px] font-black tracking-[0.18em] uppercase" fill="#24060E">
          <textPath href="#circlePath" startOffset="0%">
            EXPLORE NIYOJANA • AI SCHEDULING • SMART TRANSIT • 
          </textPath>
        </text>
      </svg>
    </div>
    <div className="absolute inset-0 flex items-center justify-center">
      <svg viewBox="0 0 100 100" className="w-10 h-10 text-[#24060E] stroke-current overflow-visible" fill="none" strokeWidth="8" strokeLinecap="round" strokeLinejoin="round">
        <path d="M20,80 Q 40,50 30,30 T 80,20" />
        <path d="M60,10 L80,20 L70,40" />
      </svg>
    </div>
  </div>
);

/**
 * BASE CLUB Hero — Adapted for NIYOJANA
 * Preserves the exact 21st.dev layout, typography, animations, floating cards, arrows and badge.
 * Theme transformed to NIYOJANA's prestigious royal burgundy, wine, rose and gold palette.
 */
export function HeroComponent({
  onSelectWorkspace,
  onReplayPreloader,
  currentUser,
  currentRole,
}) {
  return (
    <div className="min-h-screen bg-[#4A1525] flex flex-col font-sans selection:bg-[#D4AF7A] selection:text-[#24060E] relative overflow-hidden w-full">
      
      {/* Background Grid */}
      <div className="absolute inset-0 bg-[linear-gradient(to_right,#ffffff10_1px,transparent_1px),linear-gradient(to_bottom,#ffffff10_1px,transparent_1px)] bg-[size:4rem_4rem] pointer-events-none z-0"></div>

      {/* Navbar */}
      <nav className="relative z-20 flex items-center justify-between px-6 py-6 md:px-10 md:py-8 max-w-[1440px] mx-auto w-full">
        {/* Logo */}
        <div className="flex items-center gap-1 cursor-pointer">
          <div className="bg-white text-[#360F1A] font-black tracking-tight text-xs md:text-sm px-3 py-1.5 rounded-2xl rounded-bl-sm relative shadow-sm">
            NIYO
            <div className="absolute -bottom-1.5 left-0 w-3 h-3 bg-white" style={{ clipPath: 'polygon(0 0, 100% 0, 0 100%)' }}></div>
          </div>
          <div className="bg-[#D4AF7A] text-[#24060E] font-black text-xs md:text-sm px-3 py-1.5 rounded-full border-[1.5px] border-white shadow-sm">
            JANA
          </div>
        </div>

        {/* Desktop Links (Workspace Selectors) */}
        <div className="hidden md:flex items-center space-x-2">
          {[
            { label: 'Education Workspace', id: 'education' },
            { label: 'Transportation Workspace', id: 'transportation' },
            { label: 'Personal Workspace', id: 'personal' },
          ].map((item) => (
            <button
              key={item.id}
              onClick={() => onSelectWorkspace && onSelectWorkspace(item.id)}
              className="px-4 py-1.5 rounded-full border border-white/30 text-white text-xs font-semibold hover:bg-white/10 hover:border-[#D4AF7A] transition-colors cursor-pointer"
            >
              {item.label}
            </button>
          ))}
          {onReplayPreloader && (
            <button
              onClick={onReplayPreloader}
              className="px-3 py-1.5 rounded-full bg-white/10 border border-[#D4AF7A]/50 text-[#D4AF7A] text-xs font-semibold hover:bg-[#D4AF7A] hover:text-[#24060E] transition-colors cursor-pointer flex items-center gap-1"
              title="Replay Cinematic Prism Comet Preloader"
            >
              <span>✦</span> Replay Preloader
            </button>
          )}
        </div>

        {/* User / Enter Workspace Button */}
        <button
          onClick={() => onSelectWorkspace && onSelectWorkspace('education')}
          className="px-6 py-2 rounded-full border border-white text-white text-xs md:text-sm font-semibold hover:bg-[#D4AF7A] hover:text-[#24060E] hover:border-[#D4AF7A] transition-colors shadow-sm cursor-pointer"
        >
          {currentUser ? `${currentUser.fullName || currentUser.username} (${currentRole || 'User'})` : 'Enter Workspace →'}
        </button>
      </nav>

      {/* Hero Section */}
      <main className="flex-1 relative z-10 pt-8 pb-32 md:pt-12 md:pb-48 px-4 flex flex-col items-center justify-center w-full max-w-[1440px] mx-auto">
        
        {/* Massive Typography & Elements Container */}
        <div className="relative w-full max-w-5xl mx-auto flex flex-col items-center justify-center text-center z-10 mt-4 mb-16">
          
          {/* Text Stack */}
          <div className="w-full flex flex-col items-center relative z-10 space-y-2 md:space-y-4">
            
            {/* #CAMPUS */}
            <div className="w-full flex justify-start pl-[10%] md:pl-[25%] relative z-30">
              <h1 
                className="text-[clamp(4.5rem,12vw,160px)] font-black leading-[0.85] tracking-tighter text-[#D4AF7A] m-0 p-0 uppercase"
                style={{ 
                  fontFamily: '"Arial Black", Impact, sans-serif',
                  textShadow: '1px 1px 0 #24060E, 2px 2px 0 #24060E, 3px 3px 0 #24060E, 4px 4px 0 #24060E, 5px 5px 0 #24060E, 6px 6px 0 #24060E, 7px 7px 0 #24060E, 8px 8px 0 #24060E, 9px 9px 0 #24060E, 10px 10px 0 #24060E, 11px 11px 0 #24060E, 12px 12px 0 #24060E, 13px 13px 0 #24060E, 14px 14px 0 #24060E'
                }}
              >
                #CAMPUS
              </h1>
            </div>
            
            {/* NIYOJANA */}
            <div className="w-full flex justify-center relative z-20">
              <h1 
                className="text-[clamp(5rem,15vw,220px)] font-black leading-[0.85] tracking-tighter text-white m-0 p-0 uppercase"
                style={{ 
                  fontFamily: '"Arial Black", Impact, sans-serif',
                  textShadow: '1px 1px 0 #24060E, 2px 2px 0 #24060E, 3px 3px 0 #24060E, 4px 4px 0 #24060E, 5px 5px 0 #24060E, 6px 6px 0 #24060E, 7px 7px 0 #24060E, 8px 8px 0 #24060E, 9px 9px 0 #24060E, 10px 10px 0 #24060E, 11px 11px 0 #24060E, 12px 12px 0 #24060E, 13px 13px 0 #24060E, 14px 14px 0 #24060E'
                }}
              >
                NIYOJANA
              </h1>
            </div>
            
            {/* PLATFORM */}
            <div className="w-full flex justify-start pl-[15%] md:pl-[30%] relative z-10">
              <h1 
                className="text-[clamp(4.5rem,12vw,160px)] font-black leading-[0.85] tracking-tighter text-[#FFFDF9] m-0 p-0 uppercase"
                style={{ 
                  fontFamily: '"Arial Black", Impact, sans-serif',
                  textShadow: '1px 1px 0 #24060E, 2px 2px 0 #24060E, 3px 3px 0 #24060E, 4px 4px 0 #24060E, 5px 5px 0 #24060E, 6px 6px 0 #24060E, 7px 7px 0 #24060E, 8px 8px 0 #24060E, 9px 9px 0 #24060E, 10px 10px 0 #24060E, 11px 11px 0 #24060E, 12px 12px 0 #24060E, 13px 13px 0 #24060E, 14px 14px 0 #24060E'
                }}
              >
                PLATFORM
              </h1>
            </div>

          </div>

          {/* Absolute Overlays (Cards, Arrows, Badge) */}
          <div className="absolute inset-0 w-full h-full pointer-events-none">
            
            {/* Floating Glass Card 1 (Bottom Left) — Academic AI Solver */}
            <motion.div 
              animate={{ y: [0, -15, 0] }}
              transition={{ duration: 5, repeat: Infinity, ease: "easeInOut" }}
              className="absolute bottom-[10%] left-[5%] md:left-[20%] z-30 pointer-events-auto"
            >
              <div 
                onClick={() => onSelectWorkspace && onSelectWorkspace('education')}
                className="w-40 md:w-52 aspect-[3/3.5] bg-white/20 backdrop-blur-md border border-white/40 rounded-[2rem] p-5 flex flex-col items-center justify-center rotate-[-12deg] shadow-2xl hover:rotate-0 hover:scale-105 transition-all duration-500 cursor-pointer"
              >
                <div className="w-16 h-16 md:w-24 md:h-24 bg-[#722334] rounded-full flex items-center justify-center mb-4 shadow-inner border-[3px] border-white/50 overflow-hidden text-2xl md:text-3xl text-white">
                  🎓
                </div>
                <div className="text-center mt-2">
                  <p className="font-bold text-sm md:text-lg text-white">csp.solver.ai</p>
                  <p className="text-[10px] md:text-xs text-white/90 mt-1">0 hard conflicts • 99.8% opt</p>
                </div>
              </div>
            </motion.div>

            {/* Floating Glass Card 2 (Top Right) — Transit Fleet Coordinator */}
            <motion.div 
              animate={{ y: [0, -20, 0] }}
              transition={{ duration: 6, repeat: Infinity, ease: "easeInOut", delay: 1 }}
              className="absolute top-[15%] right-[5%] md:right-[22%] z-30 pointer-events-auto"
            >
              <div 
                onClick={() => onSelectWorkspace && onSelectWorkspace('transportation')}
                className="w-40 md:w-52 aspect-[3/3.5] bg-white/20 backdrop-blur-md border border-white/40 rounded-[2rem] p-5 flex flex-col items-center justify-center rotate-[12deg] shadow-2xl hover:rotate-0 hover:scale-105 transition-all duration-500 cursor-pointer"
              >
                <div className="w-16 h-16 md:w-24 md:h-24 bg-[#9E7D52] rounded-full flex items-center justify-center mb-4 shadow-inner border-[3px] border-white/50 overflow-hidden text-2xl md:text-3xl text-white">
                  🚌
                </div>
                <div className="text-center mt-2">
                  <p className="font-bold text-sm md:text-lg text-white">transit.fleet.hub</p>
                  <p className="text-[10px] md:text-xs text-white/90 mt-1">100% active routes synced</p>
                </div>
              </div>
            </motion.div>

            {/* Decorative Arrow Left */}
            <div className="absolute bottom-[0%] left-[0%] md:left-[10%] w-24 h-24 md:w-32 md:h-32 z-20">
              <ArrowGoldLeft />
            </div>

            {/* Decorative Arrow Right */}
            <div className="absolute top-[5%] right-[0%] md:right-[10%] w-24 h-24 md:w-32 md:h-32 z-20">
              <ArrowGoldRight />
            </div>

            {/* Circular Badge */}
            <div className="absolute bottom-[-10%] right-[0%] md:right-[15%] z-40 pointer-events-auto">
              <CircularBadge onClick={() => onSelectWorkspace && onSelectWorkspace('education')} />
            </div>

          </div>
        </div>
      </main>

      {/* Bottom Features Section */}
      <section className="bg-[#FAF7F2] text-[#1C1917] rounded-t-[2.5rem] md:rounded-t-[3.5rem] px-6 py-12 md:px-10 md:py-16 relative z-20 shadow-[0_-20px_50px_rgba(0,0,0,0.25)] mt-auto w-full border-t border-[#E8D3D8]">
        <div className="max-w-6xl mx-auto grid grid-cols-1 md:grid-cols-3 gap-6 md:gap-8">
          
          {/* Card 1: Education Workspace */}
          <div 
            onClick={() => onSelectWorkspace && onSelectWorkspace('education')}
            className="bg-white rounded-[2rem] p-8 flex flex-col items-center text-center relative h-64 border border-[#E8D3D8] hover:shadow-lg transition-shadow cursor-pointer"
          >
            <h3 className="text-xl md:text-2xl uppercase leading-tight mb-2 font-black text-[#360F1A]">
              CONSTRAINT-BASED<br/>ACADEMIC TIMETABLES
            </h3>
            <p className="text-[10px] md:text-xs text-[#581825]/70 font-bold mb-auto">
              Engine 3 CSP solver optimizes slots, rooms and teacher loads
            </p>
            
            {/* Pill Graphic */}
            <div className="relative w-full flex justify-center mt-6">
              <div className="flex items-center bg-[#581825] rounded-2xl p-2 pr-16 text-white shadow-lg relative z-10">
                <div className="w-8 h-8 bg-[#D4AF7A] rounded-full mr-3 border border-white/30 overflow-hidden flex-shrink-0 flex items-center justify-center text-sm">
                  📚
                </div>
                <div className="text-left">
                  <p className="text-[10px] font-bold leading-none">education.engine.v3</p>
                  <p className="text-[8px] text-white/70 leading-none mt-1">Auto-scheduling live</p>
                </div>
              </div>
              <div className="absolute right-2 top-1/2 transform -translate-y-1/2 bg-[#D4AF7A] text-[#24060E] font-black text-[10px] px-3 py-2 rounded-xl z-20 shadow-md">
                0 Conflicts
              </div>
            </div>

            {/* Arrow pointing to next card */}
            <div className="hidden md:block absolute -right-12 bottom-8 w-16 h-16 z-30">
              <ArrowBurgundy1 />
            </div>
          </div>

          {/* Card 2: Transportation Workspace */}
          <div 
            onClick={() => onSelectWorkspace && onSelectWorkspace('transportation')}
            className="bg-white rounded-[2rem] p-8 flex flex-col items-center text-center relative h-64 border border-[#E8D3D8] hover:shadow-lg transition-shadow cursor-pointer"
          >
            <h3 className="text-xl md:text-2xl uppercase leading-tight mb-2 font-black text-[#360F1A]">
              TRANSIT FLEET &<br/>STUDENT ROUTES
            </h3>
            <p className="text-[10px] md:text-xs text-[#581825]/70 font-bold mb-auto">
              Autonomous bus allocations, stops and driver rosters
            </p>
            
            {/* Pill Graphic */}
            <div className="relative w-full flex justify-center mt-6">
              <div className="flex items-center bg-[#581825] rounded-full p-1.5 text-white shadow-lg">
                <div className="bg-white/20 text-white font-bold text-sm px-4 py-2 rounded-full mr-2">
                  Fleet Roster
                </div>
                <div className="font-bold text-xs px-4 text-[#D4AF7A]">
                  ACTIVE
                </div>
              </div>
              
              {/* Small floating gold pill */}
              <div className="absolute -bottom-6 right-1/3 bg-[#D4AF7A] rounded-full p-2.5 shadow-lg transform rotate-12 z-20 text-[#24060E]">
                 <svg viewBox="0 0 24 24" className="w-4 h-4 text-[#24060E] stroke-current" fill="none" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round">
                    <path d="M7 17L17 7M17 7H7M17 7V17" />
                 </svg>
              </div>
            </div>

            {/* Arrow pointing to next card */}
            <div className="hidden md:block absolute -right-12 bottom-8 w-16 h-16 z-30">
              <ArrowBurgundy2 />
            </div>
          </div>

          {/* Card 3: Personal Workspace */}
          <div 
            onClick={() => onSelectWorkspace && onSelectWorkspace('personal')}
            className="bg-white rounded-[2rem] p-8 flex flex-col items-center text-center relative h-64 border border-[#E8D3D8] hover:shadow-lg transition-shadow cursor-pointer"
          >
            <h3 className="text-xl md:text-2xl uppercase leading-tight mb-2 font-black text-[#360F1A]">
              ZERO-LEAKAGE<br/>PERSONAL SHIELD
            </h3>
            <p className="text-[10px] md:text-xs text-[#581825]/70 font-bold mb-auto">
              Private personal events isolated strictly by userId ownership
            </p>
            
            {/* Pill Graphic */}
            <div className="flex flex-col items-center bg-[#D4AF7A] rounded-[2rem] px-6 py-4 text-[#24060E] shadow-lg mt-6 relative w-full max-w-[200px]">
              <p className="text-[9px] font-bold uppercase tracking-wider mb-1">PRIVACY SHIELD</p>
              <p className="text-xl font-black">100% ISOLATED</p>
              
              {/* Speech bubble tail */}
              <div className="absolute -bottom-2 left-8 w-5 h-5 bg-[#D4AF7A] transform rotate-45"></div>
            </div>
          </div>

        </div>
      </section>

    </div>
  );
}

export default HeroComponent;
