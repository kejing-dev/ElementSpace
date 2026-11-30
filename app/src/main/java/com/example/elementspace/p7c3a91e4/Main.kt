package com.example.elementspace.p7c3a91e4

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.elementspace.p7c3a91e4.ui.atom.AtomScreen
import com.example.elementspace.p7c3a91e4.ui.lab.LabScreen
import com.example.elementspace.p7c3a91e4.ui.molecule.MoleculeScreen
import com.example.elementspace.p7c3a91e4.ui.navigation.WindowIds
import com.example.elementspace.p7c3a91e4.ui.navigation.WindowPlacer
import com.example.elementspace.p7c3a91e4.ui.reaction.ReactionScreen
import com.example.elementspace.p7c3a91e4.ui.table.PeriodicTableScreen
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.foundation.dsl.WorldScale

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        // Main window: the periodic table (Planar, system glass from the manifest).
        DefaultWindowContainer {
            val bounds =
                Modifier.windowConstraints(minWidth = 1200.dp, minHeight = 780.dp, maxWidth = 2000.dp, maxHeight = 1300.dp)
            PicoTheme { PeriodicTableScreen(bounds) }
        }

        // Volumes: 3D content floats without a glass backing. Large by default: a Volume keeps its physical size, so
        // at arm's length a 960 dp cube read as small and far away next to the main window.
        // Each is declared twice (v1.18.2): under its id it opens where the system puts it, straight ahead; under
        // WindowIds.side(id) it opens beside a Volume that is already there. WindowPlacer picks which.
        val size = WindowContainerSize(width = 1600.dp, height = 1600.dp, depth = 1600.dp)

        // One Volume per opened element.
        WindowContainer(id = WindowIds.ATOM_VOLUME, form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, worldScale = WorldScale.Dynamic) {
            PicoTheme { AtomScreen(bundle?.getInt(WindowIds.ARG_ATOMIC_NUMBER) ?: 1, Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }
        WindowContainer(id = WindowIds.side(WindowIds.ATOM_VOLUME), form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, placement = { WindowPlacer.place(this, WindowIds.side(WindowIds.ATOM_VOLUME)) }, worldScale = WorldScale.Dynamic) {
            PicoTheme { AtomScreen(bundle?.getInt(WindowIds.ARG_ATOMIC_NUMBER) ?: 1, Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }

        // The reaction Volume (one at a time): atoms exchanging or sharing electrons, step by step.
        WindowContainer(id = WindowIds.REACTION_VOLUME, form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, worldScale = WorldScale.Dynamic) {
            PicoTheme { ReactionScreen(Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }
        WindowContainer(id = WindowIds.side(WindowIds.REACTION_VOLUME), form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, placement = { WindowPlacer.place(this, WindowIds.side(WindowIds.REACTION_VOLUME)) }, worldScale = WorldScale.Dynamic) {
            PicoTheme { ReactionScreen(Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }

        // The molecule Volume (one at a time): ball-and-stick C / H / O molecules, or two side by side.
        WindowContainer(id = WindowIds.MOLECULE_VOLUME, form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, worldScale = WorldScale.Dynamic) {
            PicoTheme { MoleculeScreen(Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }
        WindowContainer(id = WindowIds.side(WindowIds.MOLECULE_VOLUME), form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, placement = { WindowPlacer.place(this, WindowIds.side(WindowIds.MOLECULE_VOLUME)) }, worldScale = WorldScale.Dynamic) {
            PicoTheme { MoleculeScreen(Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }

        // The lab bench Volume (one at a time): equipment on a bench and the reaction's visible phenomena.
        WindowContainer(id = WindowIds.LAB_VOLUME, form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, worldScale = WorldScale.Dynamic) {
            PicoTheme { LabScreen(Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }
        WindowContainer(id = WindowIds.side(WindowIds.LAB_VOLUME), form = Form.Volumetric, defaultSize = size, enableMaterialBackground = false, placement = { WindowPlacer.place(this, WindowIds.side(WindowIds.LAB_VOLUME)) }, worldScale = WorldScale.Dynamic) {
            PicoTheme { LabScreen(Modifier.windowConstraints(minWidth = 960.dp, minHeight = 960.dp, minDepth = 960.dp, maxWidth = 2700.dp, maxHeight = 2700.dp, maxDepth = 2700.dp)) }
        }
    }
