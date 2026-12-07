/*

Material.java
the one material setting every box shares

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

The finger joints' teeth are as deep as the wood is thick, so each tooth goes all
the way through the panel it plugs into and ends flush. Every box reads its
thickness from here; change it in this one place if the wood changes.

*/
package jimothypackage;

public final class Material
{
    // thickness of the wood being cut, in mm (the 1/4" plywood used for the boxes)
    public static final double THICKNESS = 6.0;

    private Material() { }
}
