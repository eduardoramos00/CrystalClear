package pt.ipp.isep.dei.domain.declaration.item;

import java.io.Serial;
import java.io.Serializable;

/**
 * Base abstract class for all declarable items within a Declaration of Interests.
 * Serves as a polymorphic root for sections containing heterogeneous assets, incomes, or positions.
 */
public abstract class Item implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

}