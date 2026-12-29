package com.minevra.physics.experiments

import com.minevra.physics.experiments.part1.*
import com.minevra.physics.experiments.part2.*
import com.minevra.physics.model.ExperimentSpec

object ExperimentRegistry {
    private val specs: Map<String, ExperimentSpec<*>> = mapOf(
        // Part 1: Mechanics (8)
        "projectile-motion" to projectileMotionSpec,
        "inclined-plane" to inclinedPlaneSpec,
        "atwood-machine" to atwoodMachineSpec,
        "collisions-momentum" to collisionsMomentumSpec,
        "pendulum-lab" to pendulumLabSpec,
        "spring-mass-shm" to springMassShmSpec,
        "rotational-motion" to rotationalMotionSpec,
        "kepler-orbits" to keplerOrbitsSpec,

        // Part 1: Fluids & Thermo (5)
        "bernoulli-venturi" to bernoulliVenturiSpec,
        "archimedes-buoyancy" to archimedesBuoyancySpec,
        "ideal-gas-kinetic" to idealGasKineticSpec,
        "carnot-engine" to carnotEngineSpec,
        "heat-blackbody" to heatBlackbodySpec,

        // Part 1: Waves & Optics (6)
        "wave-interference" to waveInterferenceSpec,
        "doppler-effect" to dopplerEffectSpec,
        "standing-waves" to standingWavesSpec,
        "geometric-optics" to geometricOpticsSpec,
        "snell-total-reflection" to snellTotalReflectionSpec,
        "polarization-malus" to polarizationMalusSpec,

        // Part 1: Electricity & Magnetism (6)
        "coulomb-electric-field" to coulombElectricFieldSpec,
        "gauss-law-spheres" to gaussLawSpheresSpec,
        "rlc-circuit-lab" to rlcCircuitLabSpec,
        "lorentz-cyclotron" to lorentzCyclotronSpec,
        "faraday-induction" to faradayInductionSpec,
        "em-wave-propagation" to emWavePropagationSpec,

        // Part 1: Modern Physics (5)
        "photoelectric-effect" to photoelectricEffectSpec,
        "rutherford-scattering" to rutherfordScatteringSpec,
        "bohr-atom-spectrum" to bohrAtomSpectrumSpec,
        "special-relativity-clock" to specialRelativityClockSpec,
        "radioactive-decay" to radioactiveDecaySpec,

        // Part 2: Analytical Mechanics (7)
        "brachistochrone" to brachistochroneSpec,
        "three-body-lagrange" to threeBodyLagrangeSpec,
        "chaos-duffing-lorenz" to chaosDuffingLorenzSpec,
        "coupled-oscillators" to coupledOscillatorsSpec,
        "coriolis-foucault" to coriolisFoucaultSpec,
        "dzhanibekov-effect" to dzhanibekovEffectSpec,
        "central-forces-veff" to centralForcesVeffSpec,

        // Part 2: Electrodynamics (7)
        "laplace-poisson-2d" to laplacePoisson2DSpec,
        "method-of-images" to methodOfImagesSpec,
        "biot-savart-mirror" to biotSavartMirrorSpec,
        "exb-drift-plasma" to exbDriftPlasmaSpec,
        "fresnel-brewster" to fresnelBrewsterSpec,
        "waveguides-modes" to waveguidesModesSpec,
        "dipole-radiation" to dipoleRadiationSpec,

        // Part 2: Quantum Mechanics (7)
        "schrodinger-1d" to schrodinger1DSpec,
        "uncertainty-fourier" to uncertaintyFourierSpec,
        "hydrogen-orbitals" to hydrogenOrbitalsSpec,
        "stern-gerlach" to sternGerlachSpec,
        "bloch-sphere-qubit" to blochSphereQubitSpec,
        "quantum-harmonic" to quantumHarmonicSpec,
        "bell-chsh" to bellChshSpec,

        // Part 2: Statistical Physics (5)
        "ising-2d" to ising2DSpec,
        "lennard-jones-md" to lennardJonesMdSpec,
        "quantum-statistics" to quantumStatisticsSpec,
        "random-walk-diffusion" to randomWalkDiffusionSpec,
        "percolation-theory" to percolationTheorySpec,

        // Part 2: Advanced Optics (4)
        "fourier-fft-lab" to fourierFftLabSpec,
        "interferometer-lab" to interferometerLabSpec,
        "chladni-membranes" to chladniMembranesSpec,
        "dispersion-phase-group" to dispersionPhaseGroupSpec,

        // Part 2: Solid State (3)
        "kronig-penney" to kronigPenneySpec,
        "bravais-brillouin" to bravaisBrillouinSpec,
        "pn-junction" to pnJunctionSpec,

        // Part 2: Relativity & Astro (4)
        "minkowski-spacetime" to minkowskiSpacetimeSpec,
        "schwarzschild-lensing" to schwarzschildLensingSpec,
        "flrw-cosmology" to flrwCosmologySpec,
        "n-body-gravity" to nBodyGravitySpec,

        // Part 2: Computational (3)
        "lbm-wind-tunnel" to lbmWindTunnelSpec,
        "numerical-integrators" to numericalIntegratorsSpec,
        "vector-calculus-viz" to vectorCalculusVizSpec
    )

    fun get(id: String): ExperimentSpec<*> = specs[id] ?: projectileMotionSpec
}
