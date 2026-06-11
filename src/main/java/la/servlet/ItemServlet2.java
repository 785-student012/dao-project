package la.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import la.bean.ItemBean;
import la.dao.DAOException;
import la.dao.ItemDAO2;

@WebServlet("/ItemServlet2")
public class ItemServlet2 extends HttpServlet {

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		try {
			//リクエストパラメータの文字コード（エンコーディング）を設定
			request.setCharacterEncoding("UTF-8");
			// パラメータの解析
			String action = request.getParameter("action");
			// モデルのDAOを生成
			ItemDAO2 dao = new ItemDAO2();
			// パラメータなしの場合は全レコード表示
			if (action == null || action.isEmpty()) {
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			} 
			// addは追加
			else if ("add".equals(action)) { //action.equals.("add")
				//リクエストパラメータを取得
				String name = request.getParameter("name");
				//リクエストパラメータのデータ型を変換
				int price = Integer.parseInt(request.getParameter("price"));
				//ItemDAO.addItemメソッドを呼び出して実行s
				dao.addItem(name, price);
				// 追加後、全レコード表示
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}
			// sortはソート
			else if (action.equals("sort")) {
				String key = request.getParameter("key");
				List<ItemBean> list = new ArrayList<>();
				
				HttpSession session = request.getSession();
				int price = 0;
				int price2 = 0;
				String name = null;
				
				try {
					if (session.getAttribute("price") != null) {
						price = (int) session.getAttribute("price");
					} else {
						price = 0;
					}
					if (session.getAttribute("price2") != null) {
						price2 = (int) session.getAttribute("price2");
					} else {
						price2 = 0;
					}
					if (session.getAttribute("name") != null) {
						name = (String) session.getAttribute("name");
					} else {
						name = null;
					}
				} catch (NumberFormatException e) {
					e.printStackTrace();
				}
				
				if ((name == null) && (price == 0) && (price2 == 0)) {
					if(key.equals("price_asc")) {
						list = dao.sortPrice(true);
					} else {
						list = dao.sortPrice(false);
					}
				} else {
					if(key.equals("price_asc")) {
						list = dao.sortAndFind(true, price, price2, name);
					} else {
						list = dao.sortAndFind(false, price, price2, name);
					}
				}
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}
			// searchは検索
			else if (action.equals("search")) {
				//リクエストパラメータを取得
				String name = "";
				int price = 0;
				int price2 = 0;
				if (!request.getParameter("price").equals("")) {
					price = Integer.parseInt(request.getParameter("price"));
				} else {
					price = 0;
				}
				
				if (!request.getParameter("price2").equals("")) {
					price2 = Integer.parseInt(request.getParameter("price2"));
				} else {
					price2 = 0;
				}
				
				name = request.getParameter("name");
				
				List<ItemBean>list = dao.findByPrice(name, price, price2);
				
				HttpSession session = request.getSession();
				session.setAttribute("name", name);
				session.setAttribute("price", price);
				session.setAttribute("price2", price2);
				
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}
			// deleteは削除
			else if (action.equals("delete")) {
				//リクエストパラメータの取得
				int code = Integer.parseInt(request.getParameter("code"));
				//ItemDAO.deleteByPrimaryKey
				dao.deleteByPrimaryKey(code);
				// 削除後、全レコード表示
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}
			//changeは修正
			else if (action.equals("change")) {
				int code = Integer.parseInt(request.getParameter("code"));
				int price = Integer.parseInt(request.getParameter("price"));
				dao.changePrice(code, price);
				List<ItemBean> list = dao.findAll();
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}			
			else {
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
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}