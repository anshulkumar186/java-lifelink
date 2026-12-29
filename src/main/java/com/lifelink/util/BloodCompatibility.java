package com.lifelink.util;

/**
 * Red-cell compatibility rule, matching the guide shown on the home page:
 * the donor must not carry an A, B or Rh (+) antigen that the recipient lacks.
 */
public final class BloodCompatibility {

    private BloodCompatibility() {
    }

    public static boolean canDonate(String donorGroup, String recipientGroup) {
        if (!ValidationUtil.isValidBloodGroup(donorGroup) || !ValidationUtil.isValidBloodGroup(recipientGroup)) {
            return false;
        }
        for (String antigen : new String[]{"A", "B", "+"}) {
            if (donorGroup.contains(antigen) && !recipientGroup.contains(antigen)) {
                return false;
            }
        }
        return true;
    }
}
