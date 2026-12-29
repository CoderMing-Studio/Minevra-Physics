package com.minevra.physics.data

import com.minevra.physics.model.CategoryId
import com.minevra.physics.model.ExperimentLevel
import com.minevra.physics.model.ExperimentMeta

object ExperimentsCatalog {
    val all: List<ExperimentMeta> = listOf(
        // ===== PART 1: HIGH SCHOOL & INTRO (30) =====
        // Mechanics (8)
        ExperimentMeta("projectile-motion", ExperimentLevel.PART1, CategoryId.MECHANICS, "Eğik Atış", "Projectile Motion"),
        ExperimentMeta("inclined-plane", ExperimentLevel.PART1, CategoryId.MECHANICS, "Sürtünmeli Eğik Düzlem", "Inclined Plane with Friction"),
        ExperimentMeta("atwood-machine", ExperimentLevel.PART1, CategoryId.MECHANICS, "Atwood Aleti ve Makara", "Atwood Machine & Pulley"),
        ExperimentMeta("collisions-momentum", ExperimentLevel.PART1, CategoryId.MECHANICS, "Çarpışmalar ve Momentum", "Collisions & Momentum"),
        ExperimentMeta("pendulum-lab", ExperimentLevel.PART1, CategoryId.MECHANICS, "Basit ve Çift Sarkaç", "Simple & Double Pendulum"),
        ExperimentMeta("spring-mass-shm", ExperimentLevel.PART1, CategoryId.MECHANICS, "Yay-Kütle (SHM)", "Spring-Mass System (SHM)"),
        ExperimentMeta("rotational-motion", ExperimentLevel.PART1, CategoryId.MECHANICS, "Dönme ve Açısal Momentum", "Rotational Motion"),
        ExperimentMeta("kepler-orbits", ExperimentLevel.PART1, CategoryId.MECHANICS, "Kepler Yörüngeleri", "Kepler's Laws & Orbits"),

        // Fluids & Thermo (5)
        ExperimentMeta("bernoulli-venturi", ExperimentLevel.PART1, CategoryId.FLUIDS_THERMO, "Bernoulli ve Venturi", "Bernoulli & Venturi"),
        ExperimentMeta("archimedes-buoyancy", ExperimentLevel.PART1, CategoryId.FLUIDS_THERMO, "Arşimet Kaldırma Kuvveti", "Archimedes' Buoyancy"),
        ExperimentMeta("ideal-gas-kinetic", ExperimentLevel.PART1, CategoryId.FLUIDS_THERMO, "İdeal Gaz ve Kinetik Teori", "Ideal Gas & Kinetic Theory"),
        ExperimentMeta("carnot-engine", ExperimentLevel.PART1, CategoryId.FLUIDS_THERMO, "Carnot Motoru ve PV", "Carnot Engine & PV"),
        ExperimentMeta("heat-blackbody", ExperimentLevel.PART1, CategoryId.FLUIDS_THERMO, "Isı İletimi ve Kara Cisim", "Heat & Blackbody Radiation"),

        // Waves & Optics (6)
        ExperimentMeta("wave-interference", ExperimentLevel.PART1, CategoryId.WAVES_OPTICS, "Dalga Girişimi ve Kırınım", "Double & Single Slit"),
        ExperimentMeta("doppler-effect", ExperimentLevel.PART1, CategoryId.WAVES_OPTICS, "Doppler Etkisi ve Mach", "Doppler Effect & Mach Cone"),
        ExperimentMeta("standing-waves", ExperimentLevel.PART1, CategoryId.WAVES_OPTICS, "Duran Dalgalar", "Standing Waves & Harmonics"),
        ExperimentMeta("geometric-optics", ExperimentLevel.PART1, CategoryId.WAVES_OPTICS, "Geometrik Optik", "Geometric Optics"),
        ExperimentMeta("snell-total-reflection", ExperimentLevel.PART1, CategoryId.WAVES_OPTICS, "Snell Yasası ve Tam Yansıma", "Snell's Law & TIR"),
        ExperimentMeta("polarization-malus", ExperimentLevel.PART1, CategoryId.WAVES_OPTICS, "Polarizasyon (Malus)", "Polarization (Malus)", has3D = true),

        // Electricity & Magnetism (6)
        ExperimentMeta("coulomb-electric-field", ExperimentLevel.PART1, CategoryId.ELECTRICITY_MAGNETISM, "Coulomb ve Elektrik Alan", "Coulomb & Electric Field"),
        ExperimentMeta("gauss-law-spheres", ExperimentLevel.PART1, CategoryId.ELECTRICITY_MAGNETISM, "Gauss Yasası ve Küreler", "Gauss's Law & Spheres"),
        ExperimentMeta("rlc-circuit-lab", ExperimentLevel.PART1, CategoryId.ELECTRICITY_MAGNETISM, "RLC Devre Laboratuvarı", "RLC Circuit Lab"),
        ExperimentMeta("lorentz-cyclotron", ExperimentLevel.PART1, CategoryId.ELECTRICITY_MAGNETISM, "Lorentz ve Siklotron", "Lorentz Force & Cyclotron", has3D = true),
        ExperimentMeta("faraday-induction", ExperimentLevel.PART1, CategoryId.ELECTRICITY_MAGNETISM, "Faraday İndüksiyonu", "Faraday Induction & Lenz"),
        ExperimentMeta("em-wave-propagation", ExperimentLevel.PART1, CategoryId.ELECTRICITY_MAGNETISM, "EM Dalga Yayılımı", "EM Wave Propagation", has3D = true),

        // Modern Physics (5)
        ExperimentMeta("photoelectric-effect", ExperimentLevel.PART1, CategoryId.MODERN_PHYSICS, "Fotoelektrik Olay", "Photoelectric Effect"),
        ExperimentMeta("rutherford-scattering", ExperimentLevel.PART1, CategoryId.MODERN_PHYSICS, "Rutherford Saçılması", "Rutherford Scattering"),
        ExperimentMeta("bohr-atom-spectrum", ExperimentLevel.PART1, CategoryId.MODERN_PHYSICS, "Bohr Atomu ve Spektrum", "Bohr Atom & Spectrum"),
        ExperimentMeta("special-relativity-clock", ExperimentLevel.PART1, CategoryId.MODERN_PHYSICS, "Özel Görelilik (Işık Saati)", "Special Relativity Clock"),
        ExperimentMeta("radioactive-decay", ExperimentLevel.PART1, CategoryId.MODERN_PHYSICS, "Radyoaktif Bozunma", "Radioactive Decay"),

        // ===== PART 2: UNIVERSITY & ADVANCED (40) =====
        // Analytical Mechanics (7)
        ExperimentMeta("brachistochrone", ExperimentLevel.PART2, CategoryId.ANALYTICAL, "Brakistokron Problemi", "Brachistochrone Problem"),
        ExperimentMeta("three-body-lagrange", ExperimentLevel.PART2, CategoryId.ANALYTICAL, "Üç Cisim ve Lagrange", "3-Body & Lagrange Points"),
        ExperimentMeta("chaos-duffing-lorenz", ExperimentLevel.PART2, CategoryId.ANALYTICAL, "Kaos: Duffing & Lorenz", "Chaos: Duffing & Lorenz", has3D = true),
        ExperimentMeta("coupled-oscillators", ExperimentLevel.PART2, CategoryId.ANALYTICAL, "Bağlı Osilatörler", "Coupled Oscillators"),
        ExperimentMeta("coriolis-foucault", ExperimentLevel.PART2, CategoryId.ANALYTICAL, "Coriolis ve Foucault", "Coriolis & Foucault"),
        ExperimentMeta("dzhanibekov-effect", ExperimentLevel.PART2, CategoryId.ANALYTICAL, "Dzhanibekov Etkisi", "Dzhanibekov Effect", has3D = true),
        ExperimentMeta("central-forces-veff", ExperimentLevel.PART2, CategoryId.ANALYTICAL, "Merkezi Kuvvetler Veff", "Central Forces & Veff"),

        // Electrodynamics (7)
        ExperimentMeta("laplace-poisson-2d", ExperimentLevel.PART2, CategoryId.ELECTRODYNAMICS, "2D Laplace ve Poisson", "2D Laplace & Poisson"),
        ExperimentMeta("method-of-images", ExperimentLevel.PART2, CategoryId.ELECTRODYNAMICS, "Görüntü Yöntemi", "Method of Images"),
        ExperimentMeta("biot-savart-mirror", ExperimentLevel.PART2, CategoryId.ELECTRODYNAMICS, "Biot-Savart ve Manyetik Şişe", "Biot-Savart & Magnetic Mirror"),
        ExperimentMeta("exb-drift-plasma", ExperimentLevel.PART2, CategoryId.ELECTRODYNAMICS, "E × B Plazma Sürüklenmesi", "E × B Drift & Plasma"),
        ExperimentMeta("fresnel-brewster", ExperimentLevel.PART2, CategoryId.ELECTRODYNAMICS, "Fresnel ve Brewster Açısı", "Fresnel & Brewster Angle"),
        ExperimentMeta("waveguides-modes", ExperimentLevel.PART2, CategoryId.ELECTRODYNAMICS, "Dalga Kılavuzları (TE/TM)", "Waveguides (TE/TM)"),
        ExperimentMeta("dipole-radiation", ExperimentLevel.PART2, CategoryId.ELECTRODYNAMICS, "Dipol Işıması", "Dipole Radiation"),

        // Quantum Mechanics (7)
        ExperimentMeta("schrodinger-1d", ExperimentLevel.PART2, CategoryId.QUANTUM, "1D Schrödinger Çözücü", "1D Schrödinger Solver"),
        ExperimentMeta("uncertainty-fourier", ExperimentLevel.PART2, CategoryId.QUANTUM, "Belirsizlik İlkesi", "Uncertainty & Wave Packet"),
        ExperimentMeta("hydrogen-orbitals", ExperimentLevel.PART2, CategoryId.QUANTUM, "Hidrojen Orbitalleri", "Hydrogen Orbitals", has3D = true),
        ExperimentMeta("stern-gerlach", ExperimentLevel.PART2, CategoryId.QUANTUM, "Stern-Gerlach Deneyi", "Stern-Gerlach Experiment"),
        ExperimentMeta("bloch-sphere-qubit", ExperimentLevel.PART2, CategoryId.QUANTUM, "Bloch Küresi ve Kübit", "Bloch Sphere & Qubit", has3D = true),
        ExperimentMeta("quantum-harmonic", ExperimentLevel.PART2, CategoryId.QUANTUM, "Kuantum Harmonik Osilatör", "Quantum Harmonic Oscillator"),
        ExperimentMeta("bell-chsh", ExperimentLevel.PART2, CategoryId.QUANTUM, "Bell Eşitsizliği (CHSH)", "Bell Inequality (CHSH)"),

        // Statistical Physics (5)
        ExperimentMeta("ising-2d", ExperimentLevel.PART2, CategoryId.STATISTICAL, "2D Ising Modeli", "2D Ising Model"),
        ExperimentMeta("lennard-jones-md", ExperimentLevel.PART2, CategoryId.STATISTICAL, "Lennard-Jones MD", "Lennard-Jones MD"),
        ExperimentMeta("quantum-statistics", ExperimentLevel.PART2, CategoryId.STATISTICAL, "Kuantum İstatistikleri", "Quantum Statistics"),
        ExperimentMeta("random-walk-diffusion", ExperimentLevel.PART2, CategoryId.STATISTICAL, "Rastgele Yürüyüş ve Difüzyon", "Random Walk & Diffusion"),
        ExperimentMeta("percolation-theory", ExperimentLevel.PART2, CategoryId.STATISTICAL, "Perkolasyon Teorisi", "Percolation Theory"),

        // Advanced Optics (4)
        ExperimentMeta("fourier-fft-lab", ExperimentLevel.PART2, CategoryId.ADVANCED_OPTICS, "Fourier Sentezleyici", "Fourier Synthesizer"),
        ExperimentMeta("interferometer-lab", ExperimentLevel.PART2, CategoryId.ADVANCED_OPTICS, "İnterferometre (Michelson)", "Michelson Interferometer"),
        ExperimentMeta("chladni-membranes", ExperimentLevel.PART2, CategoryId.ADVANCED_OPTICS, "Chladni Plakaları", "Chladni Plates"),
        ExperimentMeta("dispersion-phase-group", ExperimentLevel.PART2, CategoryId.ADVANCED_OPTICS, "Dispersiyon (Faz vs Grup)", "Dispersion (Phase vs Group)"),

        // Solid State (3)
        ExperimentMeta("kronig-penney", ExperimentLevel.PART2, CategoryId.SOLID_STATE, "Kronig-Penney Bant Yapısı", "Kronig-Penney Bands"),
        ExperimentMeta("bravais-brillouin", ExperimentLevel.PART2, CategoryId.SOLID_STATE, "Bravais ve Brillouin", "Bravais & Brillouin", has3D = true),
        ExperimentMeta("pn-junction", ExperimentLevel.PART2, CategoryId.SOLID_STATE, "p-n Eklemi", "p-n Junction"),

        // Relativity & Astro (4)
        ExperimentMeta("minkowski-spacetime", ExperimentLevel.PART2, CategoryId.RELATIVITY_ASTRO, "Minkowski Uzay-Zamanı", "Minkowski Spacetime"),
        ExperimentMeta("schwarzschild-lensing", ExperimentLevel.PART2, CategoryId.RELATIVITY_ASTRO, "Schwarzschild Mercekleme", "Schwarzschild Lensing"),
        ExperimentMeta("flrw-cosmology", ExperimentLevel.PART2, CategoryId.RELATIVITY_ASTRO, "FLRW Kozmolojisi", "FLRW Cosmology"),
        ExperimentMeta("n-body-gravity", ExperimentLevel.PART2, CategoryId.RELATIVITY_ASTRO, "N-Cisim Kütleçekim", "N-Body Gravity"),

        // Computational (3)
        ExperimentMeta("lbm-wind-tunnel", ExperimentLevel.PART2, CategoryId.COMPUTATIONAL, "2D Rüzgar Tüneli (LBM)", "2D Wind Tunnel (LBM)"),
        ExperimentMeta("numerical-integrators", ExperimentLevel.PART2, CategoryId.COMPUTATIONAL, "Sayısal İntegratörler", "Numerical Integrators"),
        ExperimentMeta("vector-calculus-viz", ExperimentLevel.PART2, CategoryId.COMPUTATIONAL, "Vektör Analizi (Div & Curl)", "Vector Calculus (Div & Curl)")
    )

    fun byId(id: String): ExperimentMeta? = all.firstOrNull { it.id == id }
}
