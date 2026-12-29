package com.ikas.ai.framework.enums;

/**
 * @Description: 流程流向方式
 * @Author: qi.yilai
 * @Date: 2022/8/22 20:25
 * @Version: 1.0.0
 **/
public enum FlowDirection {

    // ------------------------------------------------------- 流出 -----------------------------------------------------------

    // 流向训练
    TRAIN,

    // 流向测试
    TEST,

    // python 扩展编程，输出最多100个Data, D1 ~ D100
    OUTPUT_D1, OUTPUT_D2, OUTPUT_D3, OUTPUT_D4, OUTPUT_D5, OUTPUT_D6, OUTPUT_D7, OUTPUT_D8, OUTPUT_D9, OUTPUT_D10,
    OUTPUT_D11, OUTPUT_D12, OUTPUT_D13, OUTPUT_D14, OUTPUT_D15, OUTPUT_D16, OUTPUT_D17, OUTPUT_D18, OUTPUT_D19, OUTPUT_D20,
    OUTPUT_D21, OUTPUT_D22, OUTPUT_D23, OUTPUT_D24, OUTPUT_D25, OUTPUT_D26, OUTPUT_D27, OUTPUT_D28, OUTPUT_D29, OUTPUT_D30,
    OUTPUT_D31, OUTPUT_D32, OUTPUT_D33, OUTPUT_D34, OUTPUT_D35, OUTPUT_D36, OUTPUT_D37, OUTPUT_D38, OUTPUT_D39, OUTPUT_D40,
    OUTPUT_D41, OUTPUT_D42, OUTPUT_D43, OUTPUT_D44, OUTPUT_D45, OUTPUT_D46, OUTPUT_D47, OUTPUT_D48, OUTPUT_D49, OUTPUT_D50,
    OUTPUT_D51, OUTPUT_D52, OUTPUT_D53, OUTPUT_D54, OUTPUT_D55, OUTPUT_D56, OUTPUT_D57, OUTPUT_D58, OUTPUT_D59, OUTPUT_D60,
    OUTPUT_D61, OUTPUT_D62, OUTPUT_D63, OUTPUT_D64, OUTPUT_D65, OUTPUT_D66, OUTPUT_D67, OUTPUT_D68, OUTPUT_D69, OUTPUT_D70,
    OUTPUT_D71, OUTPUT_D72, OUTPUT_D73, OUTPUT_D74, OUTPUT_D75, OUTPUT_D76, OUTPUT_D77, OUTPUT_D78, OUTPUT_D79, OUTPUT_D80,
    OUTPUT_D81, OUTPUT_D82, OUTPUT_D83, OUTPUT_D84, OUTPUT_D85, OUTPUT_D86, OUTPUT_D87, OUTPUT_D88, OUTPUT_D89, OUTPUT_D90,
    OUTPUT_D91, OUTPUT_D92, OUTPUT_D93, OUTPUT_D94, OUTPUT_D95, OUTPUT_D96, OUTPUT_D97, OUTPUT_D98, OUTPUT_D99, OUTPUT_D100,

    //输出最多100个模型M, M1 ~ M100
    OUTPUT_M1, OUTPUT_M2, OUTPUT_M3, OUTPUT_M4, OUTPUT_M5, OUTPUT_M6, OUTPUT_M7, OUTPUT_M8, OUTPUT_M9, OUTPUT_M10,
    OUTPUT_M11, OUTPUT_M12, OUTPUT_M13, OUTPUT_M14, OUTPUT_M15, OUTPUT_M16, OUTPUT_M17, OUTPUT_M18, OUTPUT_M19, OUTPUT_M20,
    OUTPUT_M21, OUTPUT_M22, OUTPUT_M23, OUTPUT_M24, OUTPUT_M25, OUTPUT_M26, OUTPUT_M27, OUTPUT_M28, OUTPUT_M29, OUTPUT_M30,
    OUTPUT_M31, OUTPUT_M32, OUTPUT_M33, OUTPUT_M34, OUTPUT_M35, OUTPUT_M36, OUTPUT_M37, OUTPUT_M38, OUTPUT_M39, OUTPUT_M40,
    OUTPUT_M41, OUTPUT_M42, OUTPUT_M43, OUTPUT_M44, OUTPUT_M45, OUTPUT_M46, OUTPUT_M47, OUTPUT_M48, OUTPUT_M49, OUTPUT_M50,
    OUTPUT_M51, OUTPUT_M52, OUTPUT_M53, OUTPUT_M54, OUTPUT_M55, OUTPUT_M56, OUTPUT_M57, OUTPUT_M58, OUTPUT_M59, OUTPUT_M60,
    OUTPUT_M61, OUTPUT_M62, OUTPUT_M63, OUTPUT_M64, OUTPUT_M65, OUTPUT_M66, OUTPUT_M67, OUTPUT_M68, OUTPUT_M69, OUTPUT_M70,
    OUTPUT_M71, OUTPUT_M72, OUTPUT_M73, OUTPUT_M74, OUTPUT_M75, OUTPUT_M76, OUTPUT_M77, OUTPUT_M78, OUTPUT_M79, OUTPUT_M80,
    OUTPUT_M81, OUTPUT_M82, OUTPUT_M83, OUTPUT_M84, OUTPUT_M85, OUTPUT_M86, OUTPUT_M87, OUTPUT_M88, OUTPUT_M89, OUTPUT_M90,
    OUTPUT_M91, OUTPUT_M92, OUTPUT_M93, OUTPUT_M94, OUTPUT_M95, OUTPUT_M96, OUTPUT_M97, OUTPUT_M98, OUTPUT_M99, OUTPUT_M100,

    // -------------------------------------------------------------------流入-----------------------------------------------------

    //左关联表
    LEFT_TABLE_NAME,

    //右关联表
    RIGHT_TABLE_NAME,


    // python 扩展编程，输入最多10个Data, D1 ~ D100
    INPUT_D1, INPUT_D2, INPUT_D3, INPUT_D4, INPUT_D5, INPUT_D6, INPUT_D7, INPUT_D8, INPUT_D9, INPUT_D10,
    INPUT_D11, INPUT_D12, INPUT_D13, INPUT_D14, INPUT_D15, INPUT_D16, INPUT_D17, INPUT_D18, INPUT_D19, INPUT_D20,
    INPUT_D21, INPUT_D22, INPUT_D23, INPUT_D24, INPUT_D25, INPUT_D26, INPUT_D27, INPUT_D28, INPUT_D29, INPUT_D30,
    INPUT_D31, INPUT_D32, INPUT_D33, INPUT_D34, INPUT_D35, INPUT_D36, INPUT_D37, INPUT_D38, INPUT_D39, INPUT_D40,
    INPUT_D41, INPUT_D42, INPUT_D43, INPUT_D44, INPUT_D45, INPUT_D46, INPUT_D47, INPUT_D48, INPUT_D49, INPUT_D50,
    INPUT_D51, INPUT_D52, INPUT_D53, INPUT_D54, INPUT_D55, INPUT_D56, INPUT_D57, INPUT_D58, INPUT_D59, INPUT_D60,
    INPUT_D61, INPUT_D62, INPUT_D63, INPUT_D64, INPUT_D65, INPUT_D66, INPUT_D67, INPUT_D68, INPUT_D69, INPUT_D70,
    INPUT_D71, INPUT_D72, INPUT_D73, INPUT_D74, INPUT_D75, INPUT_D76, INPUT_D77, INPUT_D78, INPUT_D79, INPUT_D80,
    INPUT_D81, INPUT_D82, INPUT_D83, INPUT_D84, INPUT_D85, INPUT_D86, INPUT_D87, INPUT_D88, INPUT_D89, INPUT_D90,
    INPUT_D91, INPUT_D92, INPUT_D93, INPUT_D94, INPUT_D95, INPUT_D96, INPUT_D97, INPUT_D98, INPUT_D99, INPUT_D100,

    // 输入最多100个模型M, M1 ~ M100
    INPUT_M1, INPUT_M2, INPUT_M3, INPUT_M4, INPUT_M5, INPUT_M6, INPUT_M7, INPUT_M8, INPUT_M9, INPUT_M10,
    INPUT_M11, INPUT_M12, INPUT_M13, INPUT_M14, INPUT_M15, INPUT_M16, INPUT_M17, INPUT_M18, INPUT_M19, INPUT_M20,
    INPUT_M21, INPUT_M22, INPUT_M23, INPUT_M24, INPUT_M25, INPUT_M26, INPUT_M27, INPUT_M28, INPUT_M29, INPUT_M30,
    INPUT_M31, INPUT_M32, INPUT_M33, INPUT_M34, INPUT_M35, INPUT_M36, INPUT_M37, INPUT_M38, INPUT_M39, INPUT_M40,
    INPUT_M41, INPUT_M42, INPUT_M43, INPUT_M44, INPUT_M45, INPUT_M46, INPUT_M47, INPUT_M48, INPUT_M49, INPUT_M50,
    INPUT_M51, INPUT_M52, INPUT_M53, INPUT_M54, INPUT_M55, INPUT_M56, INPUT_M57, INPUT_M58, INPUT_M59, INPUT_M60,
    INPUT_M61, INPUT_M62, INPUT_M63, INPUT_M64, INPUT_M65, INPUT_M66, INPUT_M67, INPUT_M68, INPUT_M69, INPUT_M70,
    INPUT_M71, INPUT_M72, INPUT_M73, INPUT_M74, INPUT_M75, INPUT_M76, INPUT_M77, INPUT_M78, INPUT_M79, INPUT_M80,
    INPUT_M81, INPUT_M82, INPUT_M83, INPUT_M84, INPUT_M85, INPUT_M86, INPUT_M87, INPUT_M88, INPUT_M89, INPUT_M90,
    INPUT_M91, INPUT_M92, INPUT_M93, INPUT_M94, INPUT_M95, INPUT_M96, INPUT_M97, INPUT_M98, INPUT_M99, INPUT_M100,

    // 专家支持(输入)
    INPUT_R1, INPUT_R2, INPUT_R3, INPUT_R4, INPUT_R5, INPUT_R6, INPUT_R7, INPUT_R8, INPUT_R9, INPUT_R10,
    INPUT_R11, INPUT_R12, INPUT_R13, INPUT_R14, INPUT_R15, INPUT_R16, INPUT_R17, INPUT_R18, INPUT_R19, INPUT_R20,
    INPUT_R21, INPUT_R22, INPUT_R23, INPUT_R24, INPUT_R25, INPUT_R26, INPUT_R27, INPUT_R28, INPUT_R29, INPUT_R30,
    INPUT_R31, INPUT_R32, INPUT_R33, INPUT_R34, INPUT_R35, INPUT_R36, INPUT_R37, INPUT_R38, INPUT_R39, INPUT_R40,
    INPUT_R41, INPUT_R42, INPUT_R43, INPUT_R44, INPUT_R45, INPUT_R46, INPUT_R47, INPUT_R48, INPUT_R49, INPUT_R50,
    INPUT_R51, INPUT_R52, INPUT_R53, INPUT_R54, INPUT_R55, INPUT_R56, INPUT_R57, INPUT_R58, INPUT_R59, INPUT_R60,
    INPUT_R61, INPUT_R62, INPUT_R63, INPUT_R64, INPUT_R65, INPUT_R66, INPUT_R67, INPUT_R68, INPUT_R69, INPUT_R70,
    INPUT_R71, INPUT_R72, INPUT_R73, INPUT_R74, INPUT_R75, INPUT_R76, INPUT_R77, INPUT_R78, INPUT_R79, INPUT_R80,
    INPUT_R81, INPUT_R82, INPUT_R83, INPUT_R84, INPUT_R85, INPUT_R86, INPUT_R87, INPUT_R88, INPUT_R89, INPUT_R90,
    INPUT_R91, INPUT_R92, INPUT_R93, INPUT_R94, INPUT_R95, INPUT_R96, INPUT_R97, INPUT_R98, INPUT_R99, INPUT_R100,

    // 专家支持(输出)
    OUTPUT_R1, OUTPUT_R2, OUTPUT_R3, OUTPUT_R4, OUTPUT_R5, OUTPUT_R6, OUTPUT_R7, OUTPUT_R8, OUTPUT_R9, OUTPUT_R10,
    OUTPUT_R11, OUTPUT_R12, OUTPUT_R13, OUTPUT_R14, OUTPUT_R15, OUTPUT_R16, OUTPUT_R17, OUTPUT_R18, OUTPUT_R19, OUTPUT_R20,
    OUTPUT_R21, OUTPUT_R22, OUTPUT_R23, OUTPUT_R24, OUTPUT_R25, OUTPUT_R26, OUTPUT_R27, OUTPUT_R28, OUTPUT_R29, OUTPUT_R30,
    OUTPUT_R31, OUTPUT_R32, OUTPUT_R33, OUTPUT_R34, OUTPUT_R35, OUTPUT_R36, OUTPUT_R37, OUTPUT_R38, OUTPUT_R39, OUTPUT_R40,
    OUTPUT_R41, OUTPUT_R42, OUTPUT_R43, OUTPUT_R44, OUTPUT_R45, OUTPUT_R46, OUTPUT_R47, OUTPUT_R48, OUTPUT_R49, OUTPUT_R50,
    OUTPUT_R51, OUTPUT_R52, OUTPUT_R53, OUTPUT_R54, OUTPUT_R55, OUTPUT_R56, OUTPUT_R57, OUTPUT_R58, OUTPUT_R59, OUTPUT_R60,
    OUTPUT_R61, OUTPUT_R62, OUTPUT_R63, OUTPUT_R64, OUTPUT_R65, OUTPUT_R66, OUTPUT_R67, OUTPUT_R68, OUTPUT_R69, OUTPUT_R70,
    OUTPUT_R71, OUTPUT_R72, OUTPUT_R73, OUTPUT_R74, OUTPUT_R75, OUTPUT_R76, OUTPUT_R77, OUTPUT_R78, OUTPUT_R79, OUTPUT_R80,
    OUTPUT_R81, OUTPUT_R82, OUTPUT_R83, OUTPUT_R84, OUTPUT_R85, OUTPUT_R86, OUTPUT_R87, OUTPUT_R88, OUTPUT_R89, OUTPUT_R90,
    OUTPUT_R91, OUTPUT_R92, OUTPUT_R93, OUTPUT_R94, OUTPUT_R95, OUTPUT_R96, OUTPUT_R97, OUTPUT_R98, OUTPUT_R99, OUTPUT_R100,

    //-----------------------------------------------------连线类型-------------------------------------------------------------

    // 模型line-type
    MODEL,

    // 数据line-type
    DATA,

    // 专家知识line-type
    R,

    // 流程参数line-type
    P;


    public static FlowDirection of(String mark) {
        for (FlowDirection flowDirection : FlowDirection.values()) {
            if (flowDirection.name().equals(mark)) {
                return flowDirection;
            }
        }
        return null;
    }

    /**
     *  判断是否是 OUTPUT_D1 ~ OUTPUT_D100
     * @param flowDirection
     * @return
     */
    public static boolean isOutputDEnum(FlowDirection flowDirection) {
        String enumName = flowDirection.name();
        if (enumName.startsWith("OUTPUT_D")) {
            String numberStr = enumName.substring(8);
            try {
                int number = Integer.parseInt(numberStr);
                if (number >= 1 && number <= 100) {
                    return true;
                }
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        return false;
    }

    /**
     *  判断是否是 INPUT_D1 ~ INPUT_D100
     * @param flowDirection
     * @return
     */
    public static boolean isInputDEnum(FlowDirection flowDirection) {
        String enumName = flowDirection.name();
        if (enumName.startsWith("INPUT_D")) {
            String numberStr = enumName.substring(7);
            try {
                int number = Integer.parseInt(numberStr);
                if (number >= 1 && number <= 100) {
                    return true;
                }
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        return false;
    }

    /**
     *  判断是否是 OUTPUT_M1 ~ OUTPUT_M100
     * @param flowDirection
     * @return
     */
    public static boolean isOutputMEnum(FlowDirection flowDirection) {
        String enumName = flowDirection.name();
        if (enumName.startsWith("OUTPUT_M")) {
            String numberStr = enumName.substring(8);
            try {
                int number = Integer.parseInt(numberStr);
                if (number >= 1 && number <= 100) {
                    return true;
                }
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        return false;
    }

    /**
     *  判断是否是 INPUT_M1 ~ INPUT_M100
     * @param flowDirection
     * @return
     */
    public static boolean isInputMEnum(FlowDirection flowDirection) {
        String enumName = flowDirection.name();
        if (enumName.startsWith("INPUT_M")) {
            String numberStr = enumName.substring(7);
            try {
                int number = Integer.parseInt(numberStr);
                if (number >= 1 && number <= 100) {
                    return true;
                }
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        return false;
    }

    /**
     *  判断是否是 INPUT_R1 ~ INPUT_R100
     * @param flowDirection
     * @return
     */
    public static boolean isInputREnum(FlowDirection flowDirection) {
        String enumName = flowDirection.name();
        if (enumName.startsWith("INPUT_R")) {
            String numberStr = enumName.substring(7);
            try {
                int number = Integer.parseInt(numberStr);
                if (number >= 1 && number <= 100) {
                    return true;
                }
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        return false;
    }

    public static boolean isInputLeftOrRightEnum(FlowDirection flowDirection) {
        if (flowDirection == LEFT_TABLE_NAME || flowDirection == FlowDirection.RIGHT_TABLE_NAME) {
            return true;
        }
        return false;
    }

    /**
     *  判断是否是 OUTPUT_R1 ~ OUTPUT_R100
     * @param flowDirection
     * @return
     */
    public static boolean isOutputREnum(FlowDirection flowDirection) {
        String enumName = flowDirection.name();
        if (enumName.startsWith("OUTPUT_R")) {
            String numberStr = enumName.substring(7);
            try {
                int number = Integer.parseInt(numberStr);
                if (number >= 1 && number <= 100) {
                    return true;
                }
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        return false;
    }
}
