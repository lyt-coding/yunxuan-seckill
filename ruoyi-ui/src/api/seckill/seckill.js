import request from '@/utils/request'

export function getDashboard() {
  return request({
    url: '/seckill/dashboard',
    method: 'get'
  })
}

export function listGoods(query) {
  return request({
    url: '/seckill/goods/list',
    method: 'get',
    params: query
  })
}

export function getGoods(seckillId) {
  return request({
    url: '/seckill/goods/' + seckillId,
    method: 'get'
  })
}

export function addGoods(data) {
  return request({
    url: '/seckill/goods',
    method: 'post',
    data: data
  })
}

export function updateGoods(data) {
  return request({
    url: '/seckill/goods',
    method: 'put',
    data: data
  })
}

export function delGoods(seckillId) {
  return request({
    url: '/seckill/goods/' + seckillId,
    method: 'delete'
  })
}

export function listOrders(query) {
  return request({
    url: '/seckill/order/list',
    method: 'get',
    params: query
  })
}

export function cancelOrder(orderNo) {
  return request({
    url: '/seckill/order/cancel/' + orderNo,
    method: 'put'
  })
}

export function mallList() {
  return request({
    url: '/seckill/mall/list',
    method: 'get'
  })
}

export function mallDetail(seckillId) {
  return request({
    url: '/seckill/mall/detail/' + seckillId,
    method: 'get'
  })
}

export function executeSeckill(seckillId) {
  return request({
    url: '/seckill/mall/execute/' + seckillId,
    method: 'post'
  })
}

export function myOrders() {
  return request({
    url: '/seckill/mall/myOrders',
    method: 'get'
  })
}

export function payOrder(orderNo) {
  return request({
    url: '/seckill/mall/pay/' + orderNo,
    method: 'post'
  })
}
