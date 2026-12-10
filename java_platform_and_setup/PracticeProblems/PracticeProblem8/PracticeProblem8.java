// Run javap -c on your class and list 3 bytecode instructions you see

public class PracticeProblem8 {
    public static void main(String[] args) {
        System.out.println("Bytecode example");
    }

    // javap -c PracticeProblem8
    // 1. getstatic - loads the System.out PrintStream
    // 2. ldc - loads a String constant onto the operand stack
    // 3. invokevirtual - invokes PrintStream.println
}
