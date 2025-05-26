package cn.edu.whut.sept.zuul.view;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ConsoleView类的单元测试
 */
public class ConsoleViewTest {
    private ConsoleView view;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;
    
    @BeforeEach
    public void setUp() {
        System.setOut(new PrintStream(outContent));
        view = new ConsoleView();
    }
    
    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }
    
    @Test
    public void testShowWelcome() {
        view.showWelcome();
        
        String output = outContent.toString();
        assertTrue(output.contains("Welcome to the World of Zuul"));
        assertTrue(output.contains("Type 'help' if you need help"));
    }
    
    @Test
    public void testShowHelp() {
        view.showHelp();
        
        String output = outContent.toString();
        assertTrue(output.contains("You are lost"));
        assertTrue(output.contains("Your command words are"));
    }
    
    @Test
    public void testShowMessage() {
        view.showMessage("This is a test message");
        
        String output = outContent.toString();
        assertTrue(output.contains("This is a test message"));
    }
    
    @Test
    public void testShowError() {
        view.showError("This is an error message");
        
        String output = outContent.toString();
        assertTrue(output.contains("Error: This is an error message"));
    }
    
    @Test
    public void testGetCommand() {
        // 模拟用户输入
        String input = "go north\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        // 创建新的ConsoleView，因为我们改变了输入流
        ConsoleView newView = new ConsoleView();
        String command = newView.getCommand();
        
        assertEquals("go north", command);
        
        // 验证提示符号
        String output = outContent.toString();
        assertTrue(output.contains("> "));
    }
    
    @Test
    public void testShowGoodbye() {
        view.showGoodbye();
        
        String output = outContent.toString();
        assertTrue(output.contains("Thank you for playing"));
        assertTrue(output.contains("Good bye"));
    }
}
