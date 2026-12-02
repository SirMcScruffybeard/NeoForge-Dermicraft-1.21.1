package net.scruffy.dermicraft.module;

/**
 * A gadget item that carries a module loadout. Implementing this is all a new gadget needs for the shared code that dispatches
 * on a stack's item (the death-persistence event today) to include it.
 */
public interface IModuleGadget {

    GadgetLoadout getLoadout();
}
