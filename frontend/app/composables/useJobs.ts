export const useJobs = () => {

    /**
     * Clears cached `useAsyncData` entries containing job data, so pages refetch after create/update/delete.
     * Covers "jobs", "job-{id}-…", "job-register-…" and the person entries, which embed the job category.
     */
    const clearJobData = () =>
        clearNuxtData(
            (key) =>
            key === "jobs"
            || key.startsWith("job-")
            || key.startsWith("person")
        );

    /**
     * Removes `undefined`, `null` and empty-string values so they are not sent as query parameters.
     * @param params query parameters
     * @returns copy of `params` without empty values
     */
    const cleanQuery = (params: object = {}): Record<string, unknown> =>
        Object.fromEntries(
            Object.entries(params).filter(([, value]) => value !== undefined && value !== null && value !== "")
        );

    /**
     * `GET` a page of jobs (paginated view), optionally filtered and sorted. All filters are optional.
     * Use it with the `useAsyncData` key "jobs", which is cleared after create/update/delete.
     * @param params filters plus `page`, `size` and `sort`
     * @returns Promise resolving to a {@link Page} of {@link JobDTO} objects
     */
    const fetchPaginated = async (params?: FilterJob): Promise<Page<JobDTO>> => {
        return await $fetch<Page<JobDTO>>("/api/jobs", {
            query: { ...cleanQuery(params), view: "paginated" },
        });
    };

    /**
     * `GET` a single job by id.
     * Use it with the `useAsyncData` key "job-{id}-details".
     * @param id job id
     * @returns Promise resolving to the {@link JobDTO}
     */
    const fetchById = async (id: number): Promise<JobDTO> => {
        return await $fetch<JobDTO>(`/api/jobs/${id}`);
    };

    /**
     * `GET` lightweight job previews matching the given filters (flat view), sorted by name.
     * At least one filter is required.
     * @param params filters, optionally `sort`
     * @returns Promise resolving to a list of {@link JobPreviewDTO} objects
     */
    const filter = async (params: FilterJob): Promise<JobPreviewDTO[]> => {
        return await $fetch<JobPreviewDTO[]>("/api/jobs", {
            query: { ...cleanQuery(params), view: "flat" },
        });
    };

    /**
     * `GET` a page of the occupation register: occupations with their related persons or citizenship entries,
     * sorted by name and optionally filtered by name or alternative name.
     * Use it with the `useAsyncData` key "job-register-{type}", which is cleared after create/update/delete.
     * @param params Register type, name filter and paging.
     * @returns A page of occupations with their entries.
     */
    const getJobRegister = async <T>(params: FilterRegister): Promise<Page<RegisterEntry<T>>> => {
        return await $fetch<Page<RegisterEntry<T>>>("/api/jobs/register", { query: params });
    };

    /**
     * `POST` a new job.
     * @param payload job data
     * @returns Promise resolving to the created {@link JobDTO}
     */
    const create = async (payload: Partial<JobDTO>): Promise<JobDTO> => {
        const data = await $fetch<JobDTO>("/api/jobs", { method: "POST", body: payload });
        clearJobData();
        return data;
    };

    /**
     * `PUT` an updated job.
     * @param id job id
     * @param payload job data
     * @returns Promise resolving to the updated {@link JobDTO}
     */
    const update = async (id: number, payload: Partial<JobDTO>): Promise<JobDTO> => {
        const data = await $fetch<JobDTO>(`/api/jobs/${id}`, { method: "PUT", body: payload });
        clearJobData();
        return data;
    };

    /**
     * `DELETE` a job by id. Fails with `409` if the job is still assigned to persons.
     * @param id job id
     * @returns Promise resolving once the job is deleted
     */
    const deleteById = async (id: number): Promise<void> => {
        await $fetch(`/api/jobs/${id}`, { method: "DELETE" });
        clearJobData();
    };

    return {
        fetchPaginated,
        fetchById,
        filter,
        getJobRegister,
        create,
        update,
        deleteById
    };
};
