package mars.mips.instructions.customlangs;

import mars.mips.hardware.*;
import mars.*;
import mars.util.*;
import mars.mips.instructions.*;
import java.util.Random;

public class BLUE32 extends CustomAssembly {

    private static boolean ballInPlay = false;
    private static final Random rng = new Random();

    @Override
    public String getName() {
        return "BLUE-32";
    }

    @Override
    public String getDescription() {
        return "Football-themed custom assembly language based on MIPS.";
    }

    @Override
    protected void populate() {
        instructionList.add(
                new BasicInstruction(
                        "ADD $t0,$t1,$t2",
                        "BLUE-32 ADD: $t0 = $t1 + $t2",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss ttttt 00000 100000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int rt = op[2];
                                int result = RegisterFile.getValue(rs) + RegisterFile.getValue(rt);
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );

        instructionList.add(
                new BasicInstruction(
                        "SUB $t0,$t1,$t2",
                        "BLUE-32 SUB: $t0 = $t1 - $t2",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss ttttt 00000 100010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int rt = op[2];
                                int result = RegisterFile.getValue(rs) - RegisterFile.getValue(rt);
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "AND $t0,$t1,$t2",
                        "BLUE-32 AND: $t0 = $t1 & $t2",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss ttttt 00000 100100",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int rt = op[2];
                                int result = RegisterFile.getValue(rs) & RegisterFile.getValue(rt);
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "OR $t0,$t1,$t2",
                        "BLUE-32 OR: $t0 = $t1 | $t2",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss ttttt 00000 100101",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int rt = op[2];
                                int result = RegisterFile.getValue(rs) | RegisterFile.getValue(rt);
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "SLT $t0,$t1,$t2",
                        "BLUE-32 SLT: $t0 = ($t1 < $t2 ? 1 : 0)",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss ttttt 00000 101010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int rt = op[2];
                                int valRs = RegisterFile.getValue(rs);
                                int valRt = RegisterFile.getValue(rt);
                                int result = (valRs < valRt) ? 1 : 0;
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "ADDI $t0,$t1,-100",
                        "BLUE-32 ADDI: $t0 = $t1 + imm",
                        BasicInstructionFormat.I_FORMAT,
                        "001000 fffff sssss tttttttttttttttt",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rt = op[0];
                                int rs = op[1];
                                int imm = op[2];
                                imm = (imm << 16) >> 16; // sign-extend 16 bits
                                int result = RegisterFile.getValue(rs) + imm;
                                RegisterFile.updateRegister(rt, result);
                            }
                        }
                )
        );

        instructionList.add(
                new BasicInstruction(
                        "LOAD $t0,100($t1)",
                        "BLUE-32 LOAD: $t0 = MEM[$t1 + offset]",
                        BasicInstructionFormat.I_FORMAT,
                        "100011 fffff sssss tttttttttttttttt",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rt = op[0];
                                int rs = op[1];
                                int offset = op[2];
                                offset = (offset << 16) >> 16;
                                int address = RegisterFile.getValue(rs) + offset;
                                try {
                                    int value = Globals.memory.getWord(address);
                                    RegisterFile.updateRegister(rt, value);
                                } catch (AddressErrorException e) {
                                    throw new ProcessingException(statement, e);
                                }
                            }
                        }
                )
        );

        instructionList.add(
                new BasicInstruction(
                        "STORE $t0,100($t1)",
                        "BLUE-32 STORE: MEM[$t1 + offset] = $t0",
                        BasicInstructionFormat.I_FORMAT,
                        "101011 fffff sssss tttttttttttttttt",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rt = op[0];
                                int rs = op[1];
                                int offset = op[2];
                                offset = (offset << 16) >> 16;
                                int address = RegisterFile.getValue(rs) + offset;
                                try {
                                    Globals.memory.setWord(address, RegisterFile.getValue(rt));
                                } catch (AddressErrorException e) {
                                    throw new ProcessingException(statement, e);
                                }
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "BEQ $t0,$t1,label",
                        "BLUE-32 BEQ: if $t0 == $t1 branch to label",
                        BasicInstructionFormat.I_BRANCH_FORMAT,
                        "000100 fffff sssss tttttttttttttttt",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rs = op[0];
                                int rt = op[1];
                                int offset = op[2];
                                if (RegisterFile.getValue(rs) == RegisterFile.getValue(rt)) {
                                    Globals.instructionSet.processBranch(offset);
                                }
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "BNE $t0,$t1,label",
                        "BLUE-32 BNE: if $t0 != $t1 branch to label",
                        BasicInstructionFormat.I_BRANCH_FORMAT,
                        "000101 fffff sssss tttttttttttttttt",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rs = op[0];
                                int rt = op[1];
                                int offset = op[2];
                                if (RegisterFile.getValue(rs) != RegisterFile.getValue(rt)) {
                                    Globals.instructionSet.processBranch(offset);
                                }
                            }
                        }
                )
        );

        instructionList.add(
                new BasicInstruction(
                        "WHISTLE",
                        "BLUE-32 WHISTLE: end of program marker (play over)",
                        BasicInstructionFormat.R_FORMAT,
                        "00000000000000000000000000000000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) {
                                // do nothing, program ends naturally
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "SNAP $t0,$t1",
                        "SNAP: $t0 = $t1; ball in play",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 000001",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                RegisterFile.updateRegister(rd, RegisterFile.getValue(rs));
                                ballInPlay = true;
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "HANDOFF $t0,$t1",
                        "HANDOFF: $t0 = $t1; $t1 = 0",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 000010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int val = RegisterFile.getValue(rs);
                                RegisterFile.updateRegister(rd, val);
                                RegisterFile.updateRegister(rs, 0);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "PASS $t0,$t1,$t2",
                        "PASS: if ballInPlay, $t0 = $t1 + $t2, else no-op",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss ttttt 00000 000011",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int rt = op[2];
                                if (ballInPlay) {
                                    int result = RegisterFile.getValue(rs) + RegisterFile.getValue(rt);
                                    RegisterFile.updateRegister(rd, result);
                                }
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "BLITZ $t0,$t1,$t2",
                        "BLITZ: $t0 = $t1 + ( $t2 << 1 )",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss ttttt 00000 000100",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int rt = op[2];
                                int result = RegisterFile.getValue(rs)
                                        + (RegisterFile.getValue(rt) << 1);
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "HUDDLE $t0",
                        "HUDDLE: broadcast value of $t0 into $t0–$t6",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff 00000 00000 00000 000101",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rs = op[0];
                                int val = RegisterFile.getValue(rs);
                                for (int reg = 8; reg <= 14; reg++) {
                                    RegisterFile.updateRegister(reg, val);
                                }
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "FIELDGOAL $t0,$t1",
                        "FIELDGOAL: $t0 = $t1 + 3",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 000110",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int result = RegisterFile.getValue(rs) + 3;
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "TOUCHDOWN $t0,$t1",
                        "TOUCHDOWN: $t0 = $t1 + 7",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 000111",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int result = RegisterFile.getValue(rs) + 7;
                                RegisterFile.updateRegister(rd, result);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "TACKLE $t0",
                        "TACKLE: $t0 = 0, ball down",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff 00000 00000 00000 001000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                RegisterFile.updateRegister(rd, 0);
                                ballInPlay = false;
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "INTERCEPT $t0,$t1",
                        "INTERCEPT: swap($t0, $t1)",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 001001",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int rs = op[1];
                                int valRd = RegisterFile.getValue(rd);
                                int valRs = RegisterFile.getValue(rs);
                                RegisterFile.updateRegister(rd, valRs);
                                RegisterFile.updateRegister(rs, valRd);
                            }
                        }
                )
        );
        instructionList.add(
                new BasicInstruction(
                        "FUMBLE $t0",
                        "FUMBLE: $t0 = pseudo-random 32-bit value",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff 00000 00000 00000 001010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] op = statement.getOperands();
                                int rd = op[0];
                                int val = rng.nextInt();
                                RegisterFile.updateRegister(rd, val);
                            }
                        }
                )
        );
    }
}

