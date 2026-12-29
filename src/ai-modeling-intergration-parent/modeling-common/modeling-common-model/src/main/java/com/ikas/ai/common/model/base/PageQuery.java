/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.ikas.ai.common.model.base;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 分页查询条件
 *
 * @author Chill
 */
@Data
@Accessors(chain = true)
public class PageQuery {

	/**
	 * 当前页
	 */
	private Integer page = 1;

	/**
	 * 每页的数量
	 */
	private Integer size = 10;

	/**
	 * 排序的字段名
	 */
	private String orderBy;
}
