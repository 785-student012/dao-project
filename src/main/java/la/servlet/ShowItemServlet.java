package la.servlet;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import la.bean.CategoryBean;
import la.bean.ItemBean;
import la.dao.DAOException;
import la.dao.ItemDAO;

@WebServlet("/ShowItemServlet")
public class ShowItemServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        try {
            // パラメータの解析
            String action = request.getParameter("action");
            if (action == null || action.length() == 0 || action.equals("top")) {
                // topまたはパラメータなしの場合はトップページを表示 
                gotoPage(request, response, "/top.jsp");
            } else if (action.equals("list")) {
            	//DAOのインスタンス化
            	ItemDAO dao = new ItemDAO();
            	//リクエストパラメータの取得と型変換
                int categoryCode = Integer.parseInt(request.getParameter("code"));
                int page = Integer.parseInt(request.getParameter("page"));
                int count = dao.countByCategory(categoryCode);
                int maxPage = count / 10;
                if ((count % 10) > 0) {
                	maxPage++;
                }
                List<ItemBean> list = dao.findByCategory(categoryCode, page);
                // Listをリクエストスコープに入れてJSPへフォーワードする
                request.setAttribute("items", list);
                request.setAttribute("count", count);
                request.setAttribute("maxPage", maxPage);
                request.setAttribute("categoryCode", categoryCode);
                gotoPage(request, response, "/list.jsp");
            } else if (action.equals("detail")) {
            	//リクエストパラメータの取得と型変換
                int categoryCode = Integer.parseInt(request.getParameter("code"));
                //DAOのインスタンス化
                ItemDAO dao = new ItemDAO();
                ItemBean list = dao.findByPrimaryKey(categoryCode);
                // Listをリクエストスコープに入れてJSPへフォーワードする
                request.setAttribute("item", list);
                gotoPage(request, response, "/item.jsp");
            } else if (action.equals("search")) {
            	//DAOのインスタンス化
	            ItemDAO dao = new ItemDAO();
            	String name = request.getParameter("keyword");
            	int page = Integer.parseInt(request.getParameter("page"));
                int count = dao.countByName(name);
                int maxPage = count / 10;
                if ((count % 10) > 0) {
                	maxPage++;
                }
                List<ItemBean> list = dao.findByName(name, page);
                // Listをリクエストスコープに入れてJSPへフォーワードする
                request.setAttribute("items", list);
                request.setAttribute("count", count);
                request.setAttribute("maxPage", maxPage);
                request.setAttribute("name", name);
                gotoPage(request, response, "/list.jsp");
            } else {
                request.setAttribute("message", "正しく操作してください。");
                gotoPage(request, response, "/errInternal.jsp");
            }
        } catch (DAOException e) {
            e.printStackTrace();
            request.setAttribute("message", "内部エラーが発生しました。");
            gotoPage(request, response, "/errInternal.jsp");
        }
    }

    private void gotoPage(HttpServletRequest request,
            HttpServletResponse response, String page) throws ServletException,
            IOException {
        RequestDispatcher rd = request.getRequestDispatcher(page);
        rd.forward(request, response);
    }

    public void init() throws ServletException {
        try {
            // カテゴリ一覧は最初にアプリケーションスコープへ入れる
            ItemDAO dao = new ItemDAO();
            List<CategoryBean> list = dao.findAllCategory();
            getServletContext().setAttribute("categories", list); //アプリケーションスコープにカテゴリリストを登録
        } catch (DAOException e) {
            e.printStackTrace();
            throw new ServletException();
        }
    }

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}