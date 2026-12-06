import { customerApi } from "./api";

export const customerService = {
    getAll: async () => {
        const response = await customerApi.get("/customers");
        return response.data;
    },

    getById: async (id) => {
        const response = await customerApi.get(`/customers/${id}`);
        return response.data;
    },

    create: async (data) => {
        const response = await customerApi.post("/customers", data);
        return response.data;
    },

    update: async (id, data) => {
        const response = await customerApi.put(`/customers/${id}`, data);
        return response.data;
    },

    delete: async (id) => {
        await customerApi.delete(`/customers/${id}`);
    }
};
