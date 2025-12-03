// 这个测试类用于测试PermissionActionVO类的正常路径和边界情况

package com.authcenter.application.casbin.vo;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class PermissionActionVOTest {

    @Test
    // 测试正常路径：actions包含多个元素，obj为非空字符串
    public void testHappyPath() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = Arrays.asList("read", "write", "delete");
        String obj = "resource1";
        vo.setActions(actions);
        vo.setObj(obj);

        assertEquals(actions, vo.getActions());
        assertEquals(obj, vo.getObj());
    }

    @Test
    // 测试边界情况：actions为空列表，obj为非空字符串
    public void testActionsEmpty() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = Collections.emptyList();
        String obj = "resource1";
        vo.setActions(actions);
        vo.setObj(obj);

        assertTrue(vo.getActions().isEmpty());
        assertEquals(obj, vo.getObj());
    }

    @Test
    // 测试边界情况：actions包含一个元素，obj为非空字符串
    public void testOneAction() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = Arrays.asList("read");
        String obj = "resource1";
        vo.setActions(actions);
        vo.setObj(obj);

        assertEquals(actions, vo.getActions());
        assertEquals(obj, vo.getObj());
    }

    @Test
    // 测试边界情况：actions为null，obj为非空字符串
    public void testActionsNull() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = null;
        String obj = "resource1";
        vo.setActions(actions);
        vo.setObj(obj);

        assertNull(vo.getActions());
        assertEquals(obj, vo.getObj());
    }

    @Test
    // 测试边界情况：actions包含多个元素，obj为空字符串
    public void testObjEmpty() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = Arrays.asList("read", "write", "delete");
        String obj = "";
        vo.setActions(actions);
        vo.setObj(obj);

        assertEquals(actions, vo.getActions());
        assertEquals(obj, vo.getObj());
    }

    @Test
    // 测试边界情况：actions包含多个元素，obj为null
    public void testObjNull() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = Arrays.asList("read", "write", "delete");
        String obj = null;
        vo.setActions(actions);
        vo.setObj(obj);

        assertEquals(actions, vo.getActions());
        assertNull(vo.getObj());
    }

    @Test
    // 测试边界情况：actions为空列表，obj为空字符串
    public void testActionsEmptyObjEmpty() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = Collections.emptyList();
        String obj = "";
        vo.setActions(actions);
        vo.setObj(obj);

        assertTrue(vo.getActions().isEmpty());
        assertEquals(obj, vo.getObj());
    }

    @Test
    // 测试边界情况：actions为null，obj为空字符串
    public void testActionsNullObjEmpty() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = null;
        String obj = "";
        vo.setActions(actions);
        vo.setObj(obj);

        assertNull(vo.getActions());
        assertEquals(obj, vo.getObj());
    }

    @Test
    // 测试边界情况：actions为空列表，obj为null
    public void testActionsEmptyObjNull() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = Collections.emptyList();
        String obj = null;
        vo.setActions(actions);
        vo.setObj(obj);

        assertTrue(vo.getActions().isEmpty());
        assertNull(vo.getObj());
    }

    @Test
    // 测试边界情况：actions为null，obj为null
    public void testActionsNullObjNull() {
        PermissionActionVO vo = new PermissionActionVO();
        List<String> actions = null;
        String obj = null;
        vo.setActions(actions);
        vo.setObj(obj);

        assertNull(vo.getActions());
        assertNull(vo.getObj());
    }
}
