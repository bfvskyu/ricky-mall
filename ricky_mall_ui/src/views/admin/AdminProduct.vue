<template>
  <div class="admin-product-container">
    <!-- 顶部搜索区 -->
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="请输入商品名称搜索"
        clearable
        style="width: 300px"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 主体表格区 -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" align="center" />
      <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="price" label="价格" width="120" align="center">
        <template #default="{ row }">
          ¥{{ row.price }}
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" align="center" />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEditDialog(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 底部分页区 -->
    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" title="编辑商品" width="480px" @close="resetForm">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="商品ID">
          <el-input :model-value="editForm.id" disabled />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="editForm.stock" :min="0" :max="999999" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option :value="1" label="上架" />
            <el-option :value="0" label="下架" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleUpdate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProductList, updateProduct } from '@/api/adminProduct'

// ---------- 搜索 & 分页状态 ----------
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ---------- 表格状态 ----------
const tableData = ref([])
const loading = ref(false)

// ---------- 弹窗状态 ----------
const dialogVisible = ref(false)
const submitLoading = ref(false)
const editForm = ref({
  id: null,
  stock: 0,
  status: 1
})

// ---------- 获取列表 ----------
async function fetchList() {
  loading.value = true
  try {
    console.log("🚀 1. 准备向后端发送获取列表请求...");
    const res = await getProductList({
      page: page.value,
      size: size.value,
      keyword: keyword.value
    })
    console.log("✅ 2. 请求成功！海关放行的数据是：", res);
    //const data = res.data
    tableData.value = res.records || [];
    total.value = res.total || 0;
    console.log("🎉 3. 表格数据赋值成功！当前表格数据：", tableData.value);
  } catch (err) {
    console.error("💥【前端红字大揭秘】捕获到致命错误：", err)
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

// ---------- 搜索 ----------
function handleSearch() {
  page.value = 1
  fetchList()
}

// ---------- 打开编辑弹窗 ----------
function openEditDialog(row) {
  editForm.value = {
    id: row.id,
    stock: row.stock,
    status: row.status
  }
  dialogVisible.value = true
}

// ---------- 提交修改 ----------
async function handleUpdate() {
  submitLoading.value = true
  try {
    await updateProduct({
      id: editForm.value.id,
      stock: editForm.value.stock,
      status: editForm.value.status
    })
    ElMessage.success('修改成功')
    dialogVisible.value = false
    fetchList()
  } catch (err) {
    ElMessage.error('修改失败')
  } finally {
    submitLoading.value = false
  }
}

// ---------- 重置表单 ----------
function resetForm() {
  editForm.value = { id: null, stock: 0, status: 1 }
}

// ---------- 初始化 ----------
onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.admin-product-container {
  padding: 20px;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.pagination-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
